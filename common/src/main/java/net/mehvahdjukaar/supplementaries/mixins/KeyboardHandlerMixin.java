package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.common.events.ClientEvents;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {


    //we need here so we can cancel normal press. cant use event
    @Inject(method = "keyPress",
            at = @At(target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(Lnet/minecraft/client/input/KeyEvent;)Lcom/mojang/blaze3d/platform/InputConstants$Key;", value = "INVOKE",
                    ordinal = 1),
            cancellable = true)
    protected void supp$onKeyPressCancellable(long windowPointer, int action, KeyEvent event, CallbackInfo ci) {
        if (ClientEvents.cancelKeyPress(event.key(), event.scancode(), action, event.modifiers())) {
            ci.cancel();
        }
    }
}
