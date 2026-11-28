package net.mehvahdjukaar.supplementaries.mixins.neoforge;

import net.mehvahdjukaar.supplementaries.common.block.IAntiquable;
import net.mehvahdjukaar.supplementaries.platform.CapabilityHandler;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignRenderer.class)
public abstract class AbstractSignRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/SignRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("TAIL"))
    private void supp$antiqueSignText(SignBlockEntity sign, SignRenderState state, float partialTicks, Vec3 cameraPosition,
                                      ModelFeatureRenderer.CrumblingOverlay breakProgress, CallbackInfo ci) {
        Level level = sign.getLevel();
        if (level == null) return;
        IAntiquable cap = level.getCapability(CapabilityHandler.ANTIQUE_TEXT_CAP, sign.getBlockPos(), sign.getBlockState(), sign, null);
        if (cap != null && cap.supplementaries$isAntique()) {
            if (state.frontText != null) state.frontText = supp$withAntiqueFont(state.frontText);
            if (state.backText != null) state.backText = supp$withAntiqueFont(state.backText);
        }
    }

    @Unique
    private static SignText supp$withAntiqueFont(SignText text) {
        FontDescription font = new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT);
        for (int i = 0; i < text.getMessages(false).length; i++) {
            Component raw = text.getMessage(i, false);
            Component f = text.getMessage(i, true);
            text = text.setMessage(i, raw.copy().withStyle(s -> s.withFont(font)), f.copy().withStyle(s -> s.withFont(font)));
        }
        return text;
    }
}
