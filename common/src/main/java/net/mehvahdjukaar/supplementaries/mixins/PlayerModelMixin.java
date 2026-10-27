package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.client.cannon.CannonRiderRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PicklePlayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin extends HumanoidModel<AvatarRenderState> {

    @Unique
    private boolean supp$hidingHead = false;

    protected PlayerModelMixin(ModelPart root) {
        super(root);
    }


    // model is shared by all players so we have to put it back for the next one!!
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void supp$hideJarredHead(AvatarRenderState state, CallbackInfo ci) {
        if (PicklePlayer.hasJarHead(state)) {
            this.head.visible = false;
            supp$hidingHead = true;
        } else if (supp$hidingHead) {
            this.head.visible = true;
            supp$hidingHead = false;
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void suppl$onlyShowRiderHead(AvatarRenderState state, CallbackInfo ci) {
        if (!CannonRiderRenderer.isRenderingFromInsideCannon(state)) return;
        this.allParts().forEach(p -> p.visible = false);
        head.visible = true;
        this.hat.visible = true;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void suppl$poseForFlight(AvatarRenderState state, CallbackInfo ci) {
        if (CannonRiderRenderer.isRenderingFromInsideCannon(state)) {
            this.head.setRotation(0, 0, 0);
            return;
        }
        if (CannonRiderRenderer.FLIGHT_VELOCITY.get(state) == null) return;

        //renderer already tilts the body
        this.head.setRotation(-Mth.HALF_PI, 0, 0);
        //superman
        this.rightArm.setRotation(Mth.PI, 0, -0.2f);
        this.leftArm.setRotation(Mth.PI, 0, 0.2f);
        float flutter = Mth.sin(state.ageInTicks * 0.8f) * 0.08f;
        this.rightLeg.setRotation(flutter, 0, 0.1f);
        this.leftLeg.setRotation(-flutter, 0, -0.1f);
    }
}
