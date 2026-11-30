package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;

public class FodderBlock extends WaterBlock {
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    private static final int MAX_LAYERS = 8;
    protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[MAX_LAYERS];

    static {
        Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(0.0D, 0.0D, 0.0D, 16.0D, l * 2D + 2D, 16.0D));
    }

    public FodderBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 8).setValue(WATERLOGGED, false));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(LAYERS) * 2 - 1;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
        // likely snow layer code
        if (pathType == PathComputationType.LAND) {
            return state.getValue(LAYERS) <= MAX_LAYERS / 2;
        }
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS) - 1];
    }


    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    //ugly but works
    @Override
    public BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos currentPos, Direction direction, BlockPos otherPos, BlockState facingState, RandomSource random) {
        if (facingState.is(this)) {
            if (direction == Direction.UP) {
                int layers = state.getValue(LAYERS);
                int missing = MAX_LAYERS - layers;
                if (missing > 0) {
                    int otherLayers = facingState.getValue(LAYERS);
                    int newOtherLayers = otherLayers - missing;
                    BlockState newOtherState;
                    if (newOtherLayers <= 0) {
                        newOtherState = Blocks.AIR.defaultBlockState();
                    } else {
                        newOtherState = facingState.setValue(LAYERS, newOtherLayers);
                    }
                    BlockState newState = state.setValue(LAYERS, layers + otherLayers - Math.max(0, newOtherLayers));
                    if (world instanceof Level level) {
                        level.setBlock(currentPos, newState, 0);
                        level.setBlock(otherPos, newOtherState, 0);
                    }
                    return newState;
                }
            } else if (direction == Direction.DOWN) {
                int layers = facingState.getValue(LAYERS);
                int missing = MAX_LAYERS - layers;
                if (missing > 0) {
                    int myLayers = state.getValue(LAYERS);
                    int myNewLayers = myLayers - missing;
                    BlockState myNewState;
                    if (myNewLayers <= 0) {
                        myNewState = Blocks.AIR.defaultBlockState();
                    } else {
                        myNewState = state.setValue(LAYERS, myNewLayers);
                    }
                    if (world instanceof Level level) {
                        level.setBlock(otherPos, state.setValue(LAYERS, layers + myLayers - Math.max(0, myNewLayers)), 0);
                    }
                    return myNewState;
                }
            }
        }
        return super.updateShape(state, world, ticks, currentPos, direction, otherPos, facingState, random);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
        if (blockstate.is(this)) {
            int i = blockstate.getValue(LAYERS);
            return blockstate.setValue(LAYERS, Math.min(MAX_LAYERS, i + 1));
        } else {
            return super.getStateForPlacement(context);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LAYERS);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() instanceof HoeItem && Utils.mayPerformBlockAction(player, pos, stack)) {
            level.playSound(player, pos, SoundEvents.HOE_TILL, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!level.isClientSide()) {

                int layers = state.getValue(FodderBlock.LAYERS);
                if (layers > 1) {
                    level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
                    level.setBlock(pos, state.setValue(FodderBlock.LAYERS, layers - 1), 11);
                } else {
                    level.destroyBlock(pos, false);
                }
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
}
