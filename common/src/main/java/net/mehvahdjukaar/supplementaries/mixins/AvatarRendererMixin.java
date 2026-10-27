package net.mehvahdjukaar.supplementaries.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonRiderRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void suppl$keepRiderAlignedWithBarrel(AvatarRenderState state, PoseStack poseStack, float bodyRot,
                                                  float scale, CallbackInfo ci) {
        if (CannonRiderRenderer.isRenderingFromInsideCannon(state)) {
            ci.cancel();
        }
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void suppl$faceAlongCannonFlight(AvatarRenderState state, PoseStack poseStack, float yBodyRot,
                                             float scale, CallbackInfo ci) {
        Vec3 vel = CannonRiderRenderer.FLIGHT_VELOCITY.get(state);
        if (vel == null || vel.lengthSqr() < 1.0E-4) return;

        float yaw = (float) (Mth.atan2(vel.z, vel.x) * Mth.RAD_TO_DEG) - 90;
        float pitch = (float) (Mth.atan2(vel.y, vel.horizontalDistance()) * Mth.RAD_TO_DEG);
        poseStack.translate(0, state.boundingBoxHeight / 2 / scale, 0);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch - 90));
        poseStack.translate(0, -0.9, 0);
        ci.cancel();
    }
}
