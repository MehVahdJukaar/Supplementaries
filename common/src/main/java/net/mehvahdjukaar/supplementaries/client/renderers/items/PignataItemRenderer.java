package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.PignataBlockTileRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public class PignataItemRenderer implements NoDataSpecialModelRenderer {

    private final PignataBlockTileRenderer renderer;


    public PignataItemRenderer(PignataBlockTileRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
                       boolean hasFoil, int outlineColor) {
        renderer.submitPignata(poseStack, collector, light, overlay);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0, 0, 0));
        output.accept(new Vector3f(1, 1, 1));
    }

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Void> bake(BakingContext context) {
            return new PignataItemRenderer(new PignataBlockTileRenderer(context.entityModelSet(), context.sprites()));
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
