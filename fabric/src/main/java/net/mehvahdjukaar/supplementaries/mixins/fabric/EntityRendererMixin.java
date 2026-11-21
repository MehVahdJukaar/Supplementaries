package net.mehvahdjukaar.supplementaries.mixins.fabric;

import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PicklePlayer;
import net.mehvahdjukaar.supplementaries.platform.SuppClientPlatformStuffImpl;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


//same spot as neo render state modifiers
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private void supp$addPickleData(Entity entity, float partialTicks, CallbackInfoReturnable<EntityRenderState> cir) {
        if ((Object) this instanceof AvatarRenderer<?> && entity instanceof Avatar avatar
                && cir.getReturnValue() instanceof AvatarRenderState state) {
            state.setData(SuppClientPlatformStuffImpl.PICKLE_DATA, PicklePlayer.extractRenderData(avatar, state));
        }
    }
}
