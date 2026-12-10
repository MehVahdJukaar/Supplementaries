package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.IPistonMotionReact;
import net.mehvahdjukaar.moonlight.core.misc.IExtendedPistonTile;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICarryingMovingPiston;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.BlockMovementHelper;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

// like the vanilla moving piston but with a configurable animation speed
public class MovingPulleyBlockEntity extends PistonMovingBlockEntity {

    private float progressStep = 0.5F;
    @Nullable
    private BlockState leadingState;
    private boolean extendPhantom = false;

    public MovingPulleyBlockEntity(BlockPos pos, BlockState blockState) {
        super(pos, blockState);
    }
    public MovingPulleyBlockEntity(BlockPos pos, BlockState blockState, BlockState movedState,
                                   Direction direction, boolean extending, boolean isSourcePiston) {
        super(pos, blockState, movedState, direction, extending, isSourcePiston);
    }

    public void setAnimationDuration(int ticks) {
        this.progressStep = ticks > 1 ? 1.0F / ticks : 0.5F;
    }

    public void setLeadingState(@Nullable BlockState state) {
        this.leadingState = state;
    }

    @Nullable
    public BlockState getLeadingState() {
        return this.leadingState;
    }

    public void setExtendPhantom(boolean value) {
        this.extendPhantom = value;
    }

    public boolean isExtendPhantom() {
        return this.extendPhantom;
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModRegistry.MOVING_PULLEY_BLOCK_TILE.get();
    }

    @Override
    public boolean isValidBlockState(BlockState state) {
        return getType().isValid(state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.progressStep != 0.5F) output.putFloat("supp_progress_step", this.progressStep);
        output.storeNullable("supp_leading_state", BlockState.CODEC, this.leadingState);
        if (this.extendPhantom) output.putBoolean("supp_extend_phantom", true);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.progressStep = input.getFloatOr("supp_progress_step", this.progressStep);
        input.read("supp_leading_state", BlockState.CODEC).ifPresent(s -> this.leadingState = s);

        this.extendPhantom = input.getBooleanOr("supp_extend_phantom", false);
    }

    //copy of PistonMovingBlockEntity.tick with progressStep instead of the hardcoded 0.5F.
    public static void tick(Level level, BlockPos pos, BlockState state, MovingPulleyBlockEntity be) {
        be.lastTicked = level.getGameTime();
        be.progressO = be.progress;
        if (be.progressO >= 1.0F) {
            if (level.isClientSide() && be.deathTicks < 5) {
                be.deathTicks++;
            } else {
                level.removeBlockEntity(pos);
                be.setRemoved();
                if (level.getBlockState(pos).is(ModRegistry.MOVING_PULLEY_BLOCK.get())) {
                    // place the new rope where the phantom rendering ended
                    if (be.extendPhantom && be.leadingState != null) {
                        BlockPos phantomLandPos = pos.relative(be.getDirection().getOpposite());
                        if (level.getBlockState(phantomLandPos).isAir()) {
                            level.setBlock(phantomLandPos, Block.updateFromNeighbourShapes(be.leadingState, level, phantomLandPos), 3);
                        }
                    }
                    BlockState movedAfter = Block.updateFromNeighbourShapes(be.getMovedState(), level, pos);
                    if (movedAfter.isAir()) {
                        level.setBlock(pos, be.getMovedState(), 84);
                        CompoundTag carriedNbt = ((ICarryingMovingPiston) be).supp$getCarriedBlockEntityNbt();
                        if (carriedNbt != null) {
                            BlockMovementHelper.restoreBlockEntity(level, pos, be.getMovedState(), carriedNbt);
                        }
                        Block.updateOrDestroy(be.getMovedState(), movedAfter, level, pos, 3);
                        onLanded(level, pos, be);
                    } else {
                        if (movedAfter.hasProperty(BlockStateProperties.WATERLOGGED)
                                && movedAfter.getValue(BlockStateProperties.WATERLOGGED)) {
                            movedAfter = movedAfter.setValue(BlockStateProperties.WATERLOGGED, false);
                        }
                        level.setBlock(pos, movedAfter, 67);
                        level.neighborChanged(pos, movedAfter.getBlock(), null);

                        CompoundTag carriedNbt = ((ICarryingMovingPiston) be).supp$getCarriedBlockEntityNbt();
                        if (carriedNbt != null) {
                            BlockMovementHelper.restoreBlockEntity(level, pos, movedAfter, carriedNbt);
                        }
                        ((ICarryingMovingPiston) be).supp$applyMovedFluid();
                        onLanded(level, pos, be);
                    }
                }
            }
        } else {
            float f = be.progress + be.progressStep;
            moveCollidedEntities(level, pos, f, be);
            moveStuckEntities(level, pos, f, be);
            be.progress = f;
            if (be.progress >= 1.0F) {
                be.progress = 1.0F;
            }
        }
        //same as moonlight mixin into vanilla piiston BE
        ((IExtendedPistonTile) be).moonlight$tickMovedBlock(level, pos);
    }

    private static void onLanded(Level level, BlockPos pos, MovingPulleyBlockEntity be) {
        if (be.getMovedState().getBlock() instanceof IPistonMotionReact r) {
            r.onMoved(level, pos, be.getMovedState(), be.getDirection(), be.isExtending());
        }
    }
}
