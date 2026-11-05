package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.misc.InvPlacer;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.IRopeConnection;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.InstantPulleyMover;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.DecoBlocksCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.InsideBlockEffectApplier;

public abstract class AbstractRopeBlock extends WaterBlock implements IRopeConnection {

    //TODO: make solid when player is not colliding
    public static final VoxelShape COLLISION_SHAPE = Block.box(0, 0, 0, 16, 13, 16);
    public static final BooleanProperty KNOT = ModBlockProperties.KNOT;

    private final Map<BlockState, VoxelShape> shapes;

    public AbstractRopeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(KNOT, false).setValue(WATERLOGGED, false));
        shapes = this.makeShapes();
    }

    private static boolean findConnectedPulley(Level world, BlockPos pos, Player player, int it, Rotation rot) {
        BlockState state = world.getBlockState(pos);
        Block b = state.getBlock();
        if (b instanceof AbstractRopeBlock) {
            return findConnectedPulley(world, pos.above(), player, it + 1, rot);
        } else if (b instanceof PulleyBlock pulley && it != 0) {
            return pulley.windPulley(state, pos, world, rot, null);
        }
        return false;
    }

    @Override
    public boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return shapes.getOrDefault(state.setValue(WATERLOGGED, false), Shapes.block());
    }

    protected abstract Map<BlockState, VoxelShape> makeShapes();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, KNOT);
    }

    @VirtualOverride("neoforge")
    public boolean isLadder(BlockState state, LevelReader world, BlockPos pos, LivingEntity entity) {
        return hasConnection(Direction.DOWN, state) && (hasConnection(Direction.UP, state) || entity.position().y() - pos.getY() < (13 / 16f));
    }

    public abstract boolean hasConnection(Direction dir, BlockState state);

    public abstract BlockState setConnection(Direction dir, BlockState state, boolean value);

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        if (!CommonConfigs.Functional.ROPE_HORIZONTAL.get()) return Shapes.empty();
        return ((!hasConnection(Direction.UP, state) && (context.isAbove(COLLISION_SHAPE, pos, true) || !hasConnection(Direction.DOWN, state)))
                || !(context instanceof EntityCollisionContext ec && ec.getEntity() instanceof LivingEntity) ?
                getShape(state, worldIn, pos, context) : Shapes.empty());

    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        boolean isHorizontal = !hasConnection(Direction.UP, state) && !hasConnection(Direction.DOWN, state);
        if (isHorizontal && CommonConfigs.Functional.ROPE_HORIZONTAL.get()) return false;
        return super.isPathfindable(state, pathComputationType);
    }

    @Override
    public BlockState updateShape(BlockState stateIn, LevelReader worldIn, ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
        super.updateShape(stateIn, worldIn, ticks, currentPos, facing, facingPos, facingState, random);
        if (!worldIn.isClientSide()) {
            ticks.scheduleTick(currentPos, this, 1);
        }

        stateIn = updateConnection(stateIn, facing, currentPos, worldIn);

        return stateIn;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (!level.isClientSide() && CompatHandler.DECO_BLOCKS) {
            BlockPos down = pos.below();
            DecoBlocksCompat.tryConvertingRopeChandelier(level.getBlockState(down), level, down);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean hasWater = context.getLevel().getFluidState(pos).getType() == Fluids.WATER;
        BlockState state = withConnections(this.defaultBlockState(), pos, world);
        state = state.setValue(WATERLOGGED, hasWater);
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!worldIn.isClientSide()) {
            worldIn.scheduleTick(pos, this, 1);
            if (CompatHandler.DECO_BLOCKS) {
                BlockPos down = pos.below();
                DecoBlocksCompat.tryConvertingRopeChandelier(worldIn.getBlockState(down), worldIn, down);
            }
        }
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos.MutableBlockPos mutable = pos.mutable().move(Direction.UP);
        BlockState upstate = world.getBlockState(mutable);
        if (upstate.getBlock() instanceof AbstractRopeBlock) {
            return true;
        } else if (IRopeConnection.isSupportingCeiling(mutable, world)) {
            return true;
        }

        if (CommonConfigs.Functional.ROPE_HORIZONTAL.get()) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos facingPos = mutable.setWithOffset(pos, direction);
                BlockState sideState = world.getBlockState(facingPos);
                Block b = sideState.getBlock();
                if (b instanceof AbstractRopeBlock) {
                    return true;
                } else if (shouldConnectToFace(this.defaultBlockState(), sideState, facingPos, direction, world))
                    return true;
            }
        }
        return false;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
        if (!this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
            return;
        }

        //fire up around me
        for (var dir : Direction.values()) {
            if (dir == Direction.UP) continue;
            if (level.getBlockState(pos.relative(dir)).is(BlockTags.FIRE)) {
                level.scheduleTick(pos.relative(dir), Blocks.FIRE, 2 + level.getRandom().nextInt(1));
                for (var d2 : Direction.Plane.HORIZONTAL) {
                    BlockPos fp = pos.relative(d2);
                    if (BaseFireBlock.canBePlacedAt(level, fp, d2.getOpposite())) {
                        BlockState fireState = BaseFireBlock.getState(level, fp);
                        if (fireState.hasProperty(FireBlock.AGE)) {
                            fireState = fireState.setValue(FireBlock.AGE, 14);
                        }
                        level.setBlockAndUpdate(fp, fireState);
                        level.scheduleTick(pos.relative(dir), Blocks.FIRE, 2 + level.getRandom().nextInt(1));
                    }
                }
                return;
            }
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        Item i = stack.getItem();

        if (i == this.asItem()) {
            if (hit.getDirection().getAxis() == Direction.Axis.Y || hasConnection(Direction.DOWN, state) || hasConnection(Direction.UP, state)) {
                //restores sheared
                if (hasConnection(Direction.UP, state) && !hasConnection(Direction.DOWN, state)) {
                    state = setConnection(Direction.DOWN, state, true);
                    level.setBlock(pos, state, 0);
                }
                if (InstantPulleyMover.addRopeDown(pos.below(), level, player, hand, this)) {
                    SoundType soundtype = state.getSoundType();
                    level.playSound(player, pos, soundtype.getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        } else if (stack.isEmpty()) {
            //leading mobs wins over pulling the rope up
            if (RopeBlock.canHoldLeashKnot(state) && !Leashable.leashableInArea(level, Vec3.atCenterOf(pos), l -> l.getLeashHolder() == player).isEmpty()) {
                if (!level.isClientSide()) LeadItem.bindPlayerMobs(player, level, pos);
                return InteractionResult.SUCCESS;
            }
            if (hasConnection(Direction.UP, state)) {
                if (findConnectedPulley(level, pos, player, 0, player.isShiftKeyDown() ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90)) {
                    return InteractionResult.SUCCESS;
                }
            }
            if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
                if (level.getBlockState(pos.below()).getBlock() instanceof AbstractRopeBlock
                        || level.getBlockState(pos.above()).getBlock() instanceof AbstractRopeBlock) {
                    if (InstantPulleyMover.removeRopeDown(pos.below(), level, this)) {
                        level.playSound(player, pos, SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 1, 0.6f);
                        if (!player.getAbilities().instabuild) {
                            Utils.addItemOrDrop(player, new ItemStack(this), InvPlacer.handOrExistingOrAnyAvoidEmptyHand(hand));
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        } else if (i instanceof ShearsItem) {
            if (hasConnection(Direction.DOWN, state)) {
                if (!level.isClientSide()) {
                    //TODO: proper sound event here
                    level.playSound(null, pos, SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.PLAYERS, 0.8F, 1.3F);
                    BlockState newState = setConnection(Direction.DOWN, state, false).setValue(KNOT, true);
                    level.setBlock(pos, newState, 3);
                    //refreshTextures below
                    //level.updateNeighborsAt(pos, newState.getBlock());
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }


    @Override
    public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        super.entityInside(state, worldIn, pos, entityIn, effectApplier, isPrecise);
        if (entityIn instanceof Arrow && !worldIn.isClientSide() && CommonConfigs.Functional.ROPE_ARROW_BREAK.get()) {
            worldIn.destroyBlock(pos, true, entityIn);
            //TODO: add proper snap sound event
            worldIn.playSound(null, pos, SoundEvents.LEAD_UNTIED, SoundSource.BLOCKS, 1, 1);
        }
    }

    //for culling
    @Override
    public boolean skipRendering(BlockState pState, BlockState pAdjacentBlockState, Direction pSide) {
        return pAdjacentBlockState.is(this) || super.skipRendering(pState, pAdjacentBlockState, pSide);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        final boolean east = hasConnection(Direction.EAST, state);
        final boolean south = hasConnection(Direction.SOUTH, state);
        final boolean west = hasConnection(Direction.WEST, state);
        final boolean north = hasConnection(Direction.NORTH, state);
        return switch (rotation) {
            case CLOCKWISE_180 -> {
                state = setConnection(Direction.NORTH, state, south);
                state = setConnection(Direction.EAST, state, west);
                state = setConnection(Direction.SOUTH, state, north);
                state = setConnection(Direction.WEST, state, east);
                yield state;
            }
            case COUNTERCLOCKWISE_90 -> {
                state = setConnection(Direction.NORTH, state, east);
                state = setConnection(Direction.EAST, state, south);
                state = setConnection(Direction.SOUTH, state, west);
                state = setConnection(Direction.WEST, state, north);
                yield state;
            }
            case CLOCKWISE_90 -> {
                state = setConnection(Direction.NORTH, state, west);
                state = setConnection(Direction.EAST, state, north);
                state = setConnection(Direction.SOUTH, state, east);
                state = setConnection(Direction.WEST, state, south);
                yield state;
            }
            default -> state;
        };
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> {
                state = setConnection(Direction.NORTH, state, hasConnection(Direction.SOUTH, state));
                state = setConnection(Direction.SOUTH, state, hasConnection(Direction.NORTH, state));
                yield state;
            }
            case FRONT_BACK -> {
                state = setConnection(Direction.EAST, state, hasConnection(Direction.WEST, state));
                state = setConnection(Direction.WEST, state, hasConnection(Direction.EAST, state));
                yield state;
            }
            default -> super.mirror(state, mirror);
        };
    }

    @Override
    public boolean canSideAcceptConnection(BlockState state, Direction direction) {
        return true;
    }


}
