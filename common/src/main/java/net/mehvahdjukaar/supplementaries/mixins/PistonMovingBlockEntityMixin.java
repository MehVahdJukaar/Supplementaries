package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mehvahdjukaar.supplementaries.common.block.cauldron.MovedFluidFiller;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICarryingMovingPiston;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.BlockMovementHelper;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;

import net.minecraft.nbt.CompoundTag;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonMovingBlockEntity.class)
public abstract class PistonMovingBlockEntityMixin extends BlockEntity implements ICarryingMovingPiston {

    @Unique
    @Nullable
    private CompoundTag supp$carriedBeNbt;

    @Unique
    @Nullable
    private BlockEntity supp$cachedCarriedBE;

    @Unique
    @Nullable
    private FluidState supp$movedFluidFill;

    public PistonMovingBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    public void supp$setMovedFluid(@Nullable FluidState fluid) {
        this.supp$movedFluidFill = fluid;
    }

    @Override
    public void supp$applyMovedFluid() {
        FluidState fluid = this.supp$movedFluidFill;
        this.supp$movedFluidFill = null;
        if (fluid == null || this.level == null) return;

        MovedFluidFiller.applyPostPlacement(this.level, this.worldPosition,
                ((PistonMovingBlockEntity) (Object) this).getMovedState(), fluid);
    }

    @Override
    public void supp$setCarriedBlockEntityNbt(@Nullable CompoundTag nbt) {
        this.supp$carriedBeNbt = nbt;
        this.supp$cachedCarriedBE = null;
    }

    @Override
    @Nullable
    public CompoundTag supp$getCarriedBlockEntityNbt() {
        return this.supp$carriedBeNbt;
    }

    @Override
    @Nullable
    public BlockEntity supp$getOrCreateCachedCarriedBlockEntity() {
        if (this.supp$cachedCarriedBE != null) return this.supp$cachedCarriedBE;
        if (this.level == null) return null;
        PistonMovingBlockEntity self = (PistonMovingBlockEntity) (Object) this;
        BlockState movedState = self.getMovedState();
        if (!(movedState.getBlock() instanceof EntityBlock entityBlock)) return null;
        BlockEntity be = entityBlock.newBlockEntity(this.worldPosition, movedState);
        if (be == null) return null;

        CompoundTag nbt = this.supp$carriedBeNbt;
        if (nbt != null && BlockMovementHelper.matchesCapturedType(be, nbt)) {
            be.loadWithComponents(nbt, this.level.registryAccess());
        }
        be.setLevel(this.level);
        be.clearRemoved();
        this.supp$cachedCarriedBE = be;
        return be;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void supp$saveCarriedBeNbt(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (this.supp$carriedBeNbt != null) {
            tag.put("supp_carried_be", this.supp$carriedBeNbt.copy());
        }
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void supp$loadCarriedBeNbt(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (tag.contains("supp_carried_be", CompoundTag.TAG_COMPOUND)) {
            this.supp$carriedBeNbt = tag.getCompound("supp_carried_be").copy();
        }
    }

    @Override
    public void supp$restoreCarriedBe() {
        CompoundTag nbt = this.supp$carriedBeNbt;
        this.supp$carriedBeNbt = null;
        this.supp$cachedCarriedBE = null;
        if (nbt == null || this.level == null) return;
        BlockState placed = this.level.getBlockState(this.worldPosition);
        if (placed.is(Blocks.MOVING_PISTON)) return;
        if (placed.isAir()) {
            if (!this.level.isClientSide) {
                BlockMovementHelper.dropCarriedContents(this.level, this.worldPosition,
                        ((PistonMovingBlockEntity) (Object) this).getMovedState(), nbt);
            }
            return;
        }
        BlockMovementHelper.restoreBlockEntity(this.level, this.worldPosition, placed, nbt);
    }

    //must be  before updateOrDestroy so the block breaks with its contents if BE were to pop when moved
    @Inject(method = "tick", at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static void supp$restoreCarriedBeBeforeDestroy(Level level, BlockPos pos, BlockState state,
                                                           PistonMovingBlockEntity be, CallbackInfo ci) {
        ((ICarryingMovingPiston) be).supp$restoreCarriedBe();
    }

    @Inject(method = "tick", at = {
            @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/world/level/block/Block;updateOrDestroy(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;I)V"),
            @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/world/level/Level;neighborChanged(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos;)V")
    })
    private static void supp$restoreCarriedBeOnTick(Level level, BlockPos pos, BlockState state,
                                                    PistonMovingBlockEntity blockEntity, CallbackInfo ci) {
        ICarryingMovingPiston carrying = (ICarryingMovingPiston) blockEntity;
        carrying.supp$restoreCarriedBe();
        carrying.supp$applyMovedFluid();
    }

    //else a moving pulley block that gets finalTicked just vanishes
    @WrapOperation(method = "finalTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean supp$alsoPlaceMovingPulleyBlocks(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || state.is(ModRegistry.MOVING_PULLEY_BLOCK.get());
    }

    @Inject(method = "finalTick", at = @At("TAIL"))
    private void supp$restoreCarriedBeOnFinalTick(CallbackInfo ci) {
        this.supp$restoreCarriedBe();
        this.supp$applyMovedFluid();
    }
}
