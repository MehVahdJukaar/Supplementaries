package net.mehvahdjukaar.supplementaries.client.renderers;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.mehvahdjukaar.supplementaries.client.ModRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

public class SphereRenderType {

    //COpy of new entity. Its its own isntance sinve, you guessed, iris, since that mod hijacks and swaps vanilla shaders
    public static final VertexFormat SPHERE_FORMAT = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("Color", VertexFormatElement.COLOR)
            .add("UV0", VertexFormatElement.UV0)
            .add("UV1", VertexFormatElement.UV1)
            .add("UV2", VertexFormatElement.UV2)
            .add("Normal", VertexFormatElement.NORMAL)
            .padding(1)
            .build();

    public static final Function<Identifier, RenderType> RENDER_TYPE = Util.memoize((resourceLocation) ->
            RenderType.create("spherify", RenderSetup.builder(ModRenderTypes.SPHERE)
                    .withTexture("Sampler0", resourceLocation)
                    .useLightmap()
                    .affectsCrumbling()
                    .createRenderSetup()));
}