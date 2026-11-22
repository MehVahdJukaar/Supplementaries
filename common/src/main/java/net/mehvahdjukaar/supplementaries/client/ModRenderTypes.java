package net.mehvahdjukaar.supplementaries.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.renderers.SphereRenderType;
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

    private static final RenderPipeline.Snippet ENTITY_SNIPPET = RenderPipeline.builder(RenderPipelines.FOG_SNIPPET)
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withUniform("Lighting", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler2")
            .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .buildSnippet();

    //vanilla entity shader can already offset its texture
    public static final RenderPipeline SLIMED = RenderPipeline.builder(ENTITY_SNIPPET)
            .withLocation(Supplementaries.res("pipeline/slimed"))
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withShaderDefine("APPLY_TEXTURE_MATRIX")
            .withSampler("Sampler1")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, true))
            .build();

    public static final RenderPipeline STATIC_NOISE = RenderPipeline.builder(ENTITY_SNIPPET)
            .withLocation(Supplementaries.res("pipeline/static_noise"))
            .withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withVertexShader("core/entity")
            .withFragmentShader(Supplementaries.res("core/static_noise"))
            .withSampler("Sampler1")
            .build();

    public static final RenderPipeline SPHERE = RenderPipeline.builder(ENTITY_SNIPPET)
            .withLocation(Supplementaries.res("pipeline/spherify"))
            .withVertexShader(Supplementaries.res("core/spherify"))
            .withFragmentShader(Supplementaries.res("core/spherify"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexFormat(SphereRenderType.SPHERE_FORMAT, VertexFormat.Mode.QUADS)
            .build();

    public static final RenderType CANNON_TRAJECTORY = makeRenderType(ModTextures.CANNON_TRAJECTORY);
    public static final RenderType CANNON_TRAJECTORY_RED = makeRenderType(ModTextures.CANNON_TRAJECTORY_RED);

    public static void registerPipelines(ClientHelper.RenderPipelineEvent event) {
        event.register(TEXTURE_STRIP);
        event.register(SLIMED);
        event.register(STATIC_NOISE);
        event.register(SPHERE);
    }


    private static RenderType makeRenderType(Identifier texture) {
        //uv scrolls past 1
        return RenderType.create("supplementaries_texture_strip", RenderSetup.builder(TEXTURE_STRIP)
                .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST))
                .useLightmap()
                .createRenderSetup());
    }
}
