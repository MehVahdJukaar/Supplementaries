package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.redstone.Orientation;

public class IronGateBlock extends FenceGateBlock implements SimpleWaterloggedBlock {

    private static final VoxelShape X_SHAPE = Block.box(6, 0, 0, 10, 16, 16);
    private static final VoxelShape Z_SHAPE = Block.box(0, 0, 6, 16, 16, 10);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private final boolean gold;
    private final BlockSetType setType;

    public IronGateBlock(Properties properties, boolean gold) {
        this(properties, gold, BlockSetType.IRON);
    }

    public IronGateBlock(Properties properties, boolean gold, BlockSetType setType) {
        super(WoodType.OAK, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, Boolean.FALSE));
        this.gold = gold;
        this.setType = setType;
    }

    private void soundAndEvent(BlockState state, Level level, BlockPos pos, @Nullable Player player) {
        boolean open = state.getValue(OPEN);
        level.playSound(player, pos, open ? this.setType.trapdoorOpen() : setType.trapdoorClose(), SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.1F + 0.9F);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    public static BlockState messWithIronBarsState(BlockGetter level, BlockPos clickedPos, BlockState original) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BooleanProperty prop = CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d);
            if (!original.getValue(prop)) {
                BlockState blockState = level.getBlockState(clickedPos.relative(d));
                if (blockState.getBlock() instanceof FenceGateBlock &&
                        blockState.getValue(FenceGateBlock.FACING).getAxis() != d.getAxis()) {
                    original = original.setValue(prop, true);
                }
            }
        }
        return original;
    }

    @Override
    public SoundType getSoundType(BlockState state) {
        return setType.soundType();
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState stateIn, LevelReader worldIn, ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
        if (stateIn.getValue(WATERLOGGED)) {
            ticks.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
        }
        if (CommonConfigs.Building.DOUBLE_IRON_GATE.get() && facing.getAxis().isVertical() &&
                facingState.getBlock() instanceof IronGateBlock && !stateIn.getValue(POWERED)) {
            boolean open = facingState.getValue(OPEN);
            if (open != stateIn.getValue(OPEN) && stateIn.getValue(FACING) == facingState.getValue(FACING)) {
                stateIn = stateIn.setValue(OPEN, open);
            }
        }
        return stateIn;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, IN_WALL, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level world = context.getLevel();
        BlockPos blockpos = context.getClickedPos();
        boolean flag = world.hasNeighborSignal(blockpos);
        Direction direction = context.getHorizontalDirection();
        FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
        BlockState state = this.defaultBlockState().setValue(WATERLOGGED, fluidstate.is(FluidTags.WATER) && fluidstate.getAmount() == 8);

        return state.setValue(FACING, direction).setValue(OPEN, flag)
                .setValue(POWERED, flag).setValue(IN_WALL, canConnect(world, blockpos, direction));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext collisionContext) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? X_SHAPE : Z_SHAPE;
    }

    //better done here cause of side + up
    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean moving) {
        if (!world.isClientSide()) {
            boolean flag = world.hasNeighborSignal(pos);
            if (state.getValue(POWERED) != flag) {
                state = state.setValue(POWERED, flag);
                if (!gold || !CommonConfigs.Building.CONSISTENT_GATE.get()) {
                    if (state.getValue(OPEN) != flag) {
                        state = state.setValue(OPEN, flag);
                        soundAndEvent(state, world, pos, null);
                    }
                }
            }
            boolean connect = canConnect(world, pos, state.getValue(FACING));
            world.setBlock(pos, state.setValue(IN_WALL, connect), 2);
        }
    }

    private boolean canConnect(LevelAccessor world, BlockPos pos, Direction dir) {
        return canConnectUp(world.getBlockState(pos.above()), world, pos.above()) ||
                canConnectSide(world.getBlockState(pos.relative(dir.getClockWise()))) ||
                canConnectSide(world.getBlockState(pos.relative(dir.getCounterClockWise())));
    }

    private boolean canConnectSide(BlockState state) {
        return state.getBlock() instanceof IronBarsBlock;
    }

    private boolean canConnectUp(BlockState state, LevelAccessor world, BlockPos pos) {
        return state.isFaceSturdy(world, pos, Direction.DOWN) || state.getBlock() instanceof IronGateBlock || state.getBlock() instanceof IronBarsBlock;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {

        if (!state.getValue(POWERED) && gold || !CommonConfigs.Building.CONSISTENT_GATE.get()) {
            Direction dir = player.getDirection();
            float yaw = player.getYRot();
            if (CompatHandler.QUARK) {
                QuarkCompat.disableFenceGateStuff();
            }
            if (CommonConfigs.Building.DOUBLE_IRON_GATE.get()) {
                BlockPos up = pos.above();
                BlockState stateUp = level.getBlockState(up);
                if (stateUp.getBlock() instanceof IronGateBlock && stateUp.setValue(IN_WALL, false) == state.setValue(IN_WALL, false))
                    openGate(stateUp, level, up, yaw);
                BlockPos down = pos.below();
                BlockState stateDown = level.getBlockState(down);
                if (stateDown.getBlock() instanceof IronGateBlock && stateDown.setValue(IN_WALL, false) == state.setValue(IN_WALL, false))
                    openGate(stateDown, level, down, yaw);
            }

            state = openGate(state, level, pos, yaw);
            soundAndEvent(state, level, pos, player);
            if (CompatHandler.QUARK) {
                QuarkCompat.enableFenceGateStuff();
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    private BlockState openGate(BlockState state, Level world, BlockPos pos, float yaw) {
        if (state.getValue(OPEN)) {
            state = state.setValue(OPEN, Boolean.FALSE);
        } else {
            Direction myDir = state.getValue(FACING);
            Direction dir = getClosest(yaw, myDir, myDir.getOpposite());
            //find the closest direction among myDir or myDir.opposite based on yaw
            state = state.setValue(FACING, dir);
            state = state.setValue(OPEN, Boolean.TRUE);
        }
        world.setBlock(pos, state, 10);
        return state;
    }

    private Direction getClosest(float yaw, Direction... valid) {
        //finish this
        Direction closest = null;
        yaw = Mth.wrapDegrees(yaw);
        float min = 360;
        for (Direction d : valid) {
            float angle = Mth.degreesDifferenceAbs(yaw, d.toYRot());
            if (angle < min) {
                min = angle;
                closest = d;
            }
        }
        return closest;
    }
}
