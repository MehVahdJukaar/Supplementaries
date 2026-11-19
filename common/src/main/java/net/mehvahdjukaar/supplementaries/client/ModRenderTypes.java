package net.mehvahdjukaar.supplementaries.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public class ModRenderTypes {

    // text shaders, just double sided
    public static final RenderPipeline TEXTURE_STRIP = RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET, RenderPipelines.FOG_SNIPPET)
            .withLocation(Supplementaries.res("pipeline/texture_strip"))
            .withVertexShader("core/rendertype_text")
            .withFragmentShader("core/rendertype_text")
            .withSampler("Sampler0")
            .withSampler("Sampler2")
            .withCull(false)
            .build();

    public static final RenderType CANNON_TRAJECTORY = makeRenderType(ModTextures.CANNON_TRAJECTORY);
    public static final RenderType CANNON_TRAJECTORY_RED = makeRenderType(ModTextures.CANNON_TRAJECTORY_RED);

    public static void registerPipelines(ClientHelper.RenderPipelineEvent event) {
        event.register(TEXTURE_STRIP);
    }


    private static RenderType makeRenderType(Identifier texture) {
        //uv scrolls past 1
        return RenderType.create("supplementaries_texture_strip", RenderSetup.builder(TEXTURE_STRIP)
                .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST))
                .useLightmap()
                .createRenderSetup());
    }
}
