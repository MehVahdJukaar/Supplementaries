package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    private Level level;
    @Shadow
    private Entity entity;
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "alignWithEntity", at = @At("HEAD"), cancellable = true)
    public void supp$setupCannonCamera(float partialTick, CallbackInfo ci) {
        var type = minecraft.options.getCameraType();
        if (CannonController.setupCamera((Camera) (Object) this,
                level, entity, !type.isFirstPerson(), type.isMirrored(), partialTick)) {
            ci.cancel();
        }
    }
}
