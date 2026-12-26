package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.common.block.blocks.DoormatBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PlanterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CatSitOnBlockGoal.class)
public abstract class CatSitOnBlockGoalMixin extends MoveToBlockGoal {

    @Unique
    private boolean supplementaries$doormat = false;

    protected CatSitOnBlockGoalMixin(PathfinderMob creature, double speedIn, int length) {
        super(creature, speedIn, length);
    }

    @Inject(method = "isValidTarget", at = @At("HEAD"), cancellable = true)
    protected void supp$shouldMoveToCarpet(LevelReader worldIn, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        Block block = worldIn.getBlockState(pos).getBlock();
        this.supplementaries$doormat = block instanceof DoormatBlock;
        if (block instanceof PlanterBlock || this.supplementaries$doormat) {
            info.setReturnValue(true);
        }
    }
    //TODO: these arent safe

    @Override
    public double acceptedDistance() {
        return this.supplementaries$doormat ? 0.8 : super.acceptedDistance();
    }

    @Override
    protected BlockPos getMoveToTarget() {
        return this.supplementaries$doormat ? this.blockPos : super.getMoveToTarget();
    }


    //cuz default path stops 1 block short
    @Override
    protected void moveMobToBlock() {
        if (this.supplementaries$doormat) {
            Path path = this.mob.getNavigation().createPath(this.blockPos, 0);
            this.mob.getNavigation().moveTo(path, this.speedModifier);
        } else {
            super.moveMobToBlock();
        }
    }

    @Override
    public boolean shouldRecalculatePath() {
        boolean recalculate = super.shouldRecalculatePath();
        if (!this.supplementaries$doormat) return recalculate;
        if (recalculate) {
            this.moveMobToBlock();
        }
        return false;
    }

}
