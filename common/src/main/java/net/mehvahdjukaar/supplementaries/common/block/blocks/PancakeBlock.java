package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.ISoftFluidConsumer;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties.Topping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;

import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;

public class PancakeBlock extends WaterBlock implements ISoftFluidConsumer {

    public static final IntegerProperty PANCAKES = ModBlockProperties.PANCAKES_1_8;
    public static final EnumProperty<Topping> TOPPING = ModBlockProperties.TOPPING;
    protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[8];

    static {
        Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(2, 0.0D, 2, 14.0D, 2d + l * 2, 14.0D));
    }

    public PancakeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PANCAKES, 1).setValue(TOPPING, Topping.NONE).setValue(WATERLOGGED, false));
    }

    public static boolean setTopping(BlockState state, Level worldIn, BlockPos pos, Topping topping) {

        if (state.getValue(TOPPING) == Topping.NONE && topping != Topping.NONE) {
            if (!worldIn.isClientSide()) {
                worldIn.setBlock(pos, state.setValue(TOPPING, topping), 3);
                worldIn.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 1, 1.2f);
            }
            return true;
        }
        return false;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.canEat(false)) {
            player.getFoodData().eat(1, 0.1F);
            player.playSound(SoundEvents.GENERIC_EAT.value(), 1, 1);
            if (!level.isClientSide()) {

                this.removeLayer(state, pos, level, player);
                return InteractionResult.CONSUME;
            } else {
                spawnEatingCrumbs(level, hitResult, state);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;

    }

    //nudged out of the face so they dont start inside the block
    private static void spawnEatingCrumbs(Level level, BlockHitResult hit, BlockState state) {
        RandomSource random = level.getRandom();
        Vec3 bite = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()).scale(0.05));
        BlockParticleOption crumb = new BlockParticleOption(ParticleTypes.BLOCK, state);
        for (int i = 0; i < 6; i++) {
            level.addParticle(crumb,
                    bite.x + (random.nextFloat() - 0.5) * 0.2,
                    bite.y + (random.nextFloat() - 0.5) * 0.2,
                    bite.z + (random.nextFloat() - 0.5) * 0.2,
                    0, 0.05, 0);
        }
    }

    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand handIn, BlockHitResult hit) {
        Item item = stack.getItem();
        var found = Topping.fromItem(stack, level.registryAccess());
        if (setTopping(state, level, pos, found.getFirst())) {
            Item empty = found.getSecond();
            ItemStack returnItem = empty.getDefaultInstance();
            if (!player.isCreative()) Utils.swapItem(player, handIn, returnItem);
            return InteractionResult.SUCCESS;
        } else if (item == this.asItem()) {
            return InteractionResult.PASS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    private void removeLayer(BlockState state, BlockPos pos, Level world, Player player) {
        int i = state.getValue(PANCAKES);
        if (i == 8) {
            BlockPos up = pos.above();
            BlockState upState = world.getBlockState(up);
            if (upState.getBlock() == state.getBlock()) {
                removeLayer(upState, up, world, player);
                return;
            }
        }
        if (i > 1) {
            world.setBlock(pos, state.setValue(PANCAKES, i - 1), 3);
        } else {
            world.removeBlock(pos, false);
        }
        if (state.getValue(TOPPING) != Topping.NONE) {
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 8 * 20));
        }
    }


    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
        if (blockstate.is(this)) {
            return blockstate.setValue(PANCAKES, Math.min(8, blockstate.getValue(PANCAKES) + 1));
        }
        boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState().setValue(WATERLOGGED, flag);
    }

    protected boolean isValidGround(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getCollisionShape(level, pos).getFaceShape(Direction.UP).isEmpty() || state.isFaceSturdy(level, pos, Direction.UP);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
        BlockPos blockpos = pos.below();
        return this.isValidGround(worldIn.getBlockState(blockpos), worldIn, blockpos);
    }

    @Override
    public BlockState updateShape(BlockState stateIn, LevelReader worldIn, ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
        super.updateShape(stateIn, worldIn, ticks, currentPos, facing, facingPos, facingState, random);
        if (!stateIn.canSurvive(worldIn, currentPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(stateIn, worldIn, ticks, currentPos, facing, facingPos, facingState, random);
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        return useContext.getItemInHand().getItem() == this.asItem() && state.getValue(PANCAKES) < 8 || super.canBeReplaced(state, useContext);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(PANCAKES) - 1];
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PANCAKES, TOPPING, WATERLOGGED);
    }

    @Override
    public boolean tryAcceptingFluid(Level world, BlockState state, BlockPos pos, SoftFluidStack fluid) {
        Topping topping = Topping.fromFluid(fluid);
        if (state.getValue(TOPPING) == Topping.NONE && topping != Topping.NONE) {
            world.setBlock(pos, state.setValue(TOPPING, topping), 2);
            world.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 1, 1.2f);
            return true;
        }
        return false;
    }
}
