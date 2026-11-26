package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.common.block.IAntiquable;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.network.chat.FontDescription;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//@Mixin(targets = {"net/minecraft/client/gui/FontRenderer$CharacterRenderer"})
@Mixin(Font.class)
public abstract class FontRendererMixin implements IAntiquable {

    @Unique
    private boolean supplementaries$antique = false;
    @Final
    @Shadow
    private Font.Provider provider;

    @Override
    public boolean supplementaries$isAntique() {
        return supplementaries$antique;
    }

    @Override
    public void supplementaries$setAntique(boolean hasInk) {
        supplementaries$antique = hasInk;
    }

    @Inject(method = "getGlyphSource", at = @At("HEAD"), cancellable = true)
    private void supp$setAntiqueFont(FontDescription font, CallbackInfoReturnable<GlyphSource> cir) {
        if (supplementaries$antique) {
            cir.setReturnValue(this.provider.glyphs(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)));
        }
    }

}