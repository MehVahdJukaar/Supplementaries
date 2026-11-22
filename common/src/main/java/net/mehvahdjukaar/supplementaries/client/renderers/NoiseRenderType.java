package net.mehvahdjukaar.supplementaries.client.renderers;

import net.mehvahdjukaar.supplementaries.client.ModRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

public class NoiseRenderType {

    public static final Function<Identifier, RenderType> RENDER_TYPE = Util.memoize((resourceLocation) ->
            RenderType.create("static_noise", RenderSetup.builder(ModRenderTypes.STATIC_NOISE)
                    .withTexture("Sampler0", resourceLocation)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .createRenderSetup()));
}