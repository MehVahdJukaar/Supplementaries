package net.mehvahdjukaar.supplementaries.mixins.neoforge.compat;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.textures.GpuTexture;
import net.mehvahdjukaar.moonlight.api.misc.OptionalMixin;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapLightClient;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapLightHandler;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsClient;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsHandler;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@OptionalMixin(value = "net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation.MixinMapTextureManager_MapInstance")
@Mixin(value = MapTextureManager.MapInstance.class, priority = 1500)
public class CompatIFMapTextureMixin2 {

    @Shadow
    private MapItemSavedData data;

    @TargetHandler(
            mixin = "net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation.MixinMapTextureManager_MapInstance",
            name = "updateAtlasTexture"
    )
    @WrapOperation(method = "@MixinSquared:Handler",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;writeToTexture(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/platform/NativeImage;IIIIIIII)V"))
    public void supplementaries_IFupdateColoredTexture(CommandEncoder encoder, GpuTexture texture, NativeImage image,
                                                       int mipLevel, int depthOrLayer, int destX, int destY, int width, int height, int srcX, int srcY,
                                                       Operation<Void> operation) {
        MapTintColorsHandler.ColorData colorData = MapTintColorsHandler.getColorData(this.data);
        MapTintColorsClient.processTexture(colorData, image, srcX, srcY, this.data.colors);
        MapLightHandler.LightData lightData = MapLightHandler.getLightData(this.data);
        MapLightClient.processTexture(lightData, image, srcX, srcY, this.data.dimension);

        operation.call(encoder, texture, image, mipLevel, depthOrLayer, destX, destY, width, height, srcX, srcY);
    }

}
