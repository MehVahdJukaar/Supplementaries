package net.mehvahdjukaar.supplementaries.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.client.renderers.ICarryingPistonRenderState;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICarryingMovingPiston;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.PistonHeadRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonHeadRenderer.class)
public class PistonHeadRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/piston/PistonMovingBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/PistonHeadRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("TAIL"))
    private void supp$extractCarriedBlockEntity(PistonMovingBlockEntity piston, PistonHeadRenderState state, float partialTick,
                                                Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress, CallbackInfo ci) {
        ICarryingPistonRenderState carryingState = (ICarryingPistonRenderState) state;
        carryingState.supp$setCarriedState(null);

        if (!(piston instanceof ICarryingMovingPiston carrying)) return;
        if (piston.getProgress(partialTick) > 1.0F) return;
        // No carried data means this move isn't ours to draw: something else moved the block entity
        // and has its own renderer for it. Fabricating an empty one here would draw over theirs.
        if (carrying.supp$getCarriedBlockEntityNbt() == null) return;

        BlockEntity carriedBE = carrying.supp$getOrCreateCachedCarriedBlockEntity();
        if (carriedBE == null) return;

        BlockEntityRenderState carriedState = Minecraft.getInstance().getBlockEntityRenderDispatcher()
                .tryExtractRenderState(carriedBE, partialTick, null);
        if (carriedState == null) return;
        carryingState.supp$setCarriedState(carriedState);

        // For non-MODEL render shapes (e.g. chests = ENTITYBLOCK_ANIMATED), the block
        // model would draw nothing anyway, so skip vanilla rendering.
        if (piston.getMovedState().getRenderShape() != RenderShape.MODEL) {
            state.block = null;
            state.base = null;
        }
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/PistonHeadRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"))
    private void supp$submitCarriedBlockEntity(PistonHeadRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                                               CameraRenderState camera, CallbackInfo ci) {
        BlockEntityRenderState carriedState = ((ICarryingPistonRenderState) state).supp$getCarriedState();
        if (carriedState == null) return;

        poseStack.pushPose();
        poseStack.translate(state.xOffset, state.yOffset, state.zOffset);
        Minecraft.getInstance().getBlockEntityRenderDispatcher().submit(carriedState, poseStack, collector, camera);
        poseStack.popPose();
    }
}
