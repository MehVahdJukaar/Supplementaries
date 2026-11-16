package net.mehvahdjukaar.supplementaries.mixins.fabric.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mehvahdjukaar.moonlight.core.MoonlightClient;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlasTexture;
import net.mehvahdjukaar.moonlight.api.misc.OptionalMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@OptionalMixin("net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlasTexture")
@Pseudo
@Mixin(MapAtlasTexture.class)
public class CompatIFMapAtlasTextureMixin {

    @WrapOperation(
            method = {"<init>"},
            remap = true,
            at = {@At(
                    remap = true,
                    value = "NEW",
                    target = "(IIZ)Lnet/minecraft/client/renderer/texture/DynamicTexture;"
            )}
    )
    private DynamicTexture forceMipMapOn(int width, int height, boolean useCalloc, Operation<DynamicTexture> original) {
        MoonlightClient.setMipMap(true);
        var t = original.call(width, height, useCalloc);
        MoonlightClient.setMipMap(false);
        return t;
    }

}
