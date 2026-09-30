package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;

public class RelayerBlock extends DirectionalBlock {

    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final MapCodec<RelayerBlock> CODEC = simpleCodec(RelayerBlock::new);

    public RelayerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(POWER, 0).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWER, POWERED, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var dir = context.getNearestLookingDirection();
        var state = this.defaultBlockState().setValue(FACING, dir);
        int p = getSignalInFront(context.getLevel(), context.getClickedPos(), dir);
        state = state.setValue(POWER, p).setValue(POWERED, p != 0);
        return state;
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!worldIn.isClientSide()) this.updatePowerNextTick(state, worldIn, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        this.updatePowerNextTick(state, level, pos);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide() && isMoving) {
            this.updatePowerNextTick(state, level, pos);
        }
    }

    private void updatePowerNextTick(BlockState state, Level level, BlockPos pos) {
        // does it regardless if power changed. Used for repeaters as they dont give redstone updates
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            //var dir = state.getValue(FACING);
            ////  int pow = getSignalInFront(level, pos, dir);
            //  if (pow != state.getValue(POWER)) {
            level.scheduleTick(pos, this, 1);
            // }
        }
    }

    private int getSignalInFront(Level level, BlockPos pos, Direction dir) {
        var behind = pos.relative(dir);
        int pow = level.getSignal(behind, dir);
        BlockState b = level.getBlockState(behind);
        if (b.getBlock() instanceof RedStoneWireBlock) {
            pow = Math.max(b.getValue(RedStoneWireBlock.POWER), pow);
        } else if (b.getBlock() instanceof DiodeBlock) {
            pow = Math.max(b.getSignal(level, behind, b.getValue(DiodeBlock.FACING)), pow);
        } else if (b.is(this)) {
            pow = Math.max(b.getValue(POWER), pow);
        }
        return pow;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource) {
        Direction front = state.getValue(FACING);
        Direction back = front.getOpposite();

        int pow = getSignalInFront(level, pos, front);
        boolean powerChanged = pow != state.getValue(POWER);

        level.setBlock(pos, state.setValue(POWERED, pow != 0).setValue(POWER, Mth.clamp(pow, 0, 15)), 1 | 2 | 4);

        BlockPos blockPos = pos.relative(back);
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, back, Direction.UP);

        level.neighborChanged(blockPos, this, orientation);
        level.updateNeighborsAtExceptFromFacing(blockPos, this, front, orientation);
        // guarded so two relayers looking at each other dont keep waking each other up forever
        if (powerChanged) updateRelayersLookingAt(level, pos, this, back);
    }

    /**
     * Relayers can read a signal off any face of a block, but diodes (and relayers themselves) only send a block
     * update to the single block they output into. Call this to poke any relayer that is looking at pos.
     *
     * @param outputSide side the caller already updates on its own
     */
    public static void updateRelayersLookingAt(Level level, BlockPos pos, Block source, Direction outputSide) {
        for (Direction dir : Direction.values()) {
            if (dir == outputSide) continue;
            BlockPos relayerPos = pos.relative(dir);
            BlockState relayer = level.getBlockState(relayerPos);
            if (relayer.getBlock() instanceof RelayerBlock && relayer.getValue(FACING) == dir.getOpposite()) {
                level.neighborChanged(relayerPos, source, ExperimentalRedstoneUtils.initialOrientation(level, dir, Direction.UP));
            }
        }
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getSignal(level, pos, direction);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(POWERED) && state.getValue(FACING) == direction) {
            return state.getValue(POWER);
        }
        return 0;
    }

    @VirtualOverride("neoforge")
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        if (direction == null) return false;
        return direction == state.getValue(ObserverBlock.FACING);
    }

}