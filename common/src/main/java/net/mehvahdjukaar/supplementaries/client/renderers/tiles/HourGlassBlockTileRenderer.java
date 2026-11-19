package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.color.ColorHelper;
import net.mehvahdjukaar.supplementaries.common.block.blocks.HourGlassBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.HourGlassBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;


public class HourGlassBlockTileRenderer implements BlockEntityRenderer<HourGlassBlockTile, HourGlassBlockTileRenderer.State> {

    private final SpriteGetter sprites;

    public HourGlassBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
    }

    public static class State extends BlockEntityRenderState {
        @Nullable
        public Identifier texture;
        public float progress;
        public Direction dir = Direction.UP;
    }

    public static void renderSand(PoseStack poseStack, VertexConsumer builder, int combinedLightIn,
                                  int color, float height, Direction dir) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        Quaternionf q = dir.getRotation();

        poseStack.mulPose(q);

        q = new Quaternionf(q);
        q.conjugate();

        if (height != 0) {
            poseStack.pushPose();
            poseStack.translate(0, -0.25, 0);
            poseStack.mulPose(q);
            poseStack.translate(0, -0.125, 0);
            float h1 = height * 0.25f;
            VertexUtil.addCube(builder, poseStack, 0.375f, 0.3125f, 0.25f, h1, combinedLightIn, color);
            if (dir == Direction.DOWN) {
                poseStack.translate(0, -h1 - 0.25f, 0);
                VertexUtil.addCube(builder, poseStack, 0.375f, 0.3125f, 0.0625f, h1 + 0.25f, combinedLightIn, color,
                        1, false, false, false);
            }
            poseStack.popPose();
        }
        if (height != 1) {
            poseStack.pushPose();
            poseStack.translate(0, 0.25, 0);
            poseStack.mulPose(q);
            poseStack.translate(0, -0.125, 0);
            float h2 = (1 - height) * 0.25f;
            VertexUtil.addCube(builder, poseStack, 0.375f, 0.3125f, 0.25f, h2, combinedLightIn, color);
            if (dir == Direction.UP) {
                poseStack.translate(0, -h2 - 0.25, 0);
                VertexUtil.addCube(builder, poseStack, 0.375f, 0.3125f, 0.0625f, h2 + 0.25f, combinedLightIn, color,
                        1, false, false, false);
            }
            poseStack.popPose();
        }
        poseStack.popPose();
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
    public void extractRenderState(HourGlassBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        if (tile.getSandData().isEmpty()) {
            state.texture = null;

            return;
        }
        state.texture = tile.getTexture();
        state.progress = tile.getProgress(partialTicks);
        state.dir = tile.getBlockState().getValue(HourGlassBlock.FACING);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.texture == null) return;
        Identifier texture = state.texture;
        int color = 0xffffff;
        if (MiscUtils.getFestivity().isAprilsFool()) {
            color = ColorHelper.getRainbowColor(1);
            // texture = ModTextures.SAND_TEXTURE;
            texture = ModTextures.WHITE_CONCRETE_TEXTURE;
        }
        TextureAtlasSprite sprite = sprites.get(ModMaterials.get(texture));

        int light = state.lightCoords;
        int c = color;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(sprite.atlasLocation()), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            renderSand(ps, sprite.wrap(buffer), light, c, state.progress, state.dir);
        });
    }
}
