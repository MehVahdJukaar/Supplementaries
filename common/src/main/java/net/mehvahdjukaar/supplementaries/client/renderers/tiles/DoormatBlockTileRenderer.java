package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.supplementaries.client.TextUtils;
import net.mehvahdjukaar.supplementaries.common.block.TextHolder;
import net.mehvahdjukaar.supplementaries.common.block.tiles.DoormatBlockTile;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DoormatBlockTileRenderer implements BlockEntityRenderer<DoormatBlockTile, DoormatBlockTileRenderer.State> {
    public static final int LINE_SEPARATION = 15;

    private final Font font;

    public DoormatBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        font = context.font();
    }

    public static class State extends BlockEntityRenderState {
        @Nullable
        public TextHolder text;
        public Direction dir = Direction.NORTH;
        public boolean veryNear;
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DoormatBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        LOD lod = LOD.at(tile);
        state.text = lod.isNear() ? tile.getTextHolder() : null;
        state.veryNear = lod.isVeryNear();
        state.dir = tile.getDirection();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        TextHolder textHolder = state.text;
        if (textHolder == null) return;

        poseStack.pushPose();

        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(RotHlpr.rot(state.dir));
        poseStack.mulPose(RotHlpr.X90);

        // render text
        poseStack.translate(0, -0.010416667F * 19, -0.0625 - 0.005);
        poseStack.scale(0.010416667F, 0.010416667F, -0.010416667F);

        boolean veryNear = state.veryNear;
        var prop = TextUtil.renderProperties(textHolder.getColor(), textHolder.hasGlowingText(),
                ClientConfigs.getSignColorMult(),
                state.lightCoords,
                textHolder.supplementaries$isAntique() ? Style.EMPTY.withFont(new FontDescription.Resource(ModTextures.ANTIQUABLE_FONT)) : Style.EMPTY,
                Direction.UP.step(), () -> veryNear);

        TextUtils.submitTextHolderLines(textHolder, LINE_SEPARATION, font, poseStack, collector, prop);

        poseStack.popPose();
    }
}
