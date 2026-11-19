package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BubbleBlockTile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class BubbleBlockTileRenderer implements BlockEntityRenderer<BubbleBlockTile, BubbleBlockTileRenderer.State> {

    private final SpriteGetter sprites;

    public BubbleBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        sprites = context.sprites();
    }

    public static class State extends BlockEntityRenderState {
        public float scale;
        public float time;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BubbleBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);

        state.scale = tile.getScale(partialTicks);
        state.time = VertexModels.getBubbleTime(tile.getBlockPos(), tile.getLevel(), partialTicks);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);

        float scale = state.scale;
        poseStack.scale(scale, scale, scale);

        var sprite = sprites.get(ModMaterials.BUBBLE_BLOCK_MATERIAL);
        int light = state.lightCoords;
        float time = state.time;
        collector.submitCustomGeometry(poseStack, Sheets.translucentBlockSheet(),
                (pose, buffer) -> VertexModels.renderBubble(buffer, pose, sprite, light, time));

        poseStack.popPose();
    }


}
