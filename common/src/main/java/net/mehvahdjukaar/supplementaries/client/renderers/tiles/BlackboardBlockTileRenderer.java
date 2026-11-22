package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.NoiseRenderType;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BlackboardBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;


public class BlackboardBlockTileRenderer implements BlockEntityRenderer<BlackboardBlockTile, BlackboardBlockTileRenderer.State> {

    public static final int WIDTH = 6;

    private final Minecraft mc;
    private final boolean noise;
    private final SpriteGetter sprites;

    public BlackboardBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.mc = Minecraft.getInstance();
        this.noise = MiscUtils.getFestivity().isAprilsFool();
        this.sprites = context.sprites();
    }

    public static class State extends BlockEntityRenderState {

        public Direction dir = Direction.NORTH;
        @Nullable
        public Vector2i hoveredPixel;
        public boolean hasNoise;
    }

    @Override
    public int getViewDistance() {
        return noise ? 64 : 8;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlackboardBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.hoveredPixel = null;
        state.hasNoise = false;
        if ((!CommonConfigs.Building.BLACKBOARD_MODE.get().canManualDraw()) && !noise) return;

        Direction dir = tile.getDirection();
        BlockPos pos = tile.getBlockPos();
        state.dir = dir;

        LOD lod = LOD.at(tile);

        if (lod.isPlaneCulled(dir, WIDTH / 16f)) return;

        if (noise) {
            state.hasNoise = true;
            return;
        }


        HitResult hit = mc.hitResult;
        Player player = mc.player;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK && player != null && !player.isSecondaryUseActive()) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            if (blockHit.getBlockPos().equals(pos) && dir == blockHit.getDirection()) {
                if (Utils.mayPerformBlockAction(player, pos, player.getMainHandItem())
                        && BlackboardBlock.getStackChalkColor(player.getMainHandItem()) != null) {
                    state.hoveredPixel = BlackboardBlock.getHitSubPixel(blockHit);
                }
            }
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.hasNoise) {
            int lu = VertexUtil.lightU(state.lightCoords);
            int lv = VertexUtil.lightV(state.lightCoords);

            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(RotHlpr.rot(state.dir));
            poseStack.translate(-0.5, -0.5, 0.1875 - 0.001);


            TextureAtlasSprite sprite = sprites.get(ModMaterials.BLACKBOARD_OUTLINE);

            collector.submitCustomGeometry(poseStack, NoiseRenderType.RENDER_TYPE.apply(sprite.atlasLocation()), (pose, buffer) -> {
                PoseStack ps = new PoseStack();
                ps.last().set(pose);
                VertexUtil.addQuad(sprite.wrap(buffer), ps, 0, 0, 1, 1,
                        0, 0, 1, 1,
                        255, 255, 255, 255,
                        lu, lv);
            });

            poseStack.popPose();

            return;
        }

        Vector2i pair = state.hoveredPixel;
        if (pair == null) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(RotHlpr.rot(state.dir));
        poseStack.translate(-0.5, -0.5, 0.1875 - 0.001);

        int lu = VertexUtil.lightU(state.lightCoords);
        int lv = VertexUtil.lightV(state.lightCoords);

        float p = 1 / 16f;
        float x = pair.x() * p;
        float y = pair.y() * p;

        TextureAtlasSprite sprite = sprites.get(ModMaterials.BLACKBOARD_OUTLINE);

        poseStack.translate(1 - x - p, 1 - y - p, 0);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(sprite.atlasLocation()), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            VertexUtil.addQuad(sprite.wrap(buffer), ps, 0, 0, p, p, lu, lv);
        });

        //  collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(sprite.atlasLocation()), (pose, buffer) -> VertexUtil.addQuad(sprite.wrap(buffer), poseStack, 0, 0, p, p, lu, lv));
        poseStack.popPose();
    }
}
