package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;


public class BubbleBlockItemRenderer implements NoDataSpecialModelRenderer {

    private final SpriteGetter sprites;


    public BubbleBlockItemRenderer(SpriteGetter sprites) {
        this.sprites = sprites;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
                       boolean hasFoil, int outlineColor) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        Minecraft minecraft = Minecraft.getInstance();
        var sprite = sprites.get(ModMaterials.BUBBLE_BLOCK_MATERIAL);

        float time = VertexModels.getBubbleTime(BlockPos.ZERO, minecraft.level,
                minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        collector.submitCustomGeometry(poseStack, Sheets.translucentBlockSheet(),
                (pose, buffer) -> VertexModels.renderBubble(buffer, pose, sprite, light, time));
        poseStack.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0, 0, 0));
        output.accept(new Vector3f(1, 1, 1)); //todo: verify this
    }

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {


        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Void> bake(BakingContext context) {
            return new BubbleBlockItemRenderer(context.sprites());
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
