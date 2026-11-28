package net.mehvahdjukaar.supplementaries.client.renderers.platform;

import net.mehvahdjukaar.supplementaries.client.LumiseneFluidRenderProperties;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

public class LumiseneFluidRenderPropertiesImpl extends LumiseneFluidRenderProperties implements IClientFluidTypeExtensions {

    /*
    @Override
    public Identifier getFlowingTexture() {
        return SINGLE_FLOWING_TEXTURE;
    }
    */

    /*
    @Override
    public Identifier getStillTexture() {
        return SINGLE_STILL_TEXTURE;
    }
    */

    @Override
    public Identifier getRenderOverlayTexture(Minecraft mc) {
        return UNDERWATER_TEXTURE;
    }

    @Override
    public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
        fluidFogColor.set(1F, 246 / 255f, 208 / 255f, fluidFogColor.w);
    }

    @Override
    public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
        fogData.environmentalStart = 0.1f;
        fogData.environmentalEnd = 8;
        fogData.skyEnd = fogData.environmentalEnd;
        fogData.cloudEnd = fogData.environmentalEnd;
    }
}
