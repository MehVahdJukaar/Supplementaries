package net.mehvahdjukaar.supplementaries.client.renderers.tiles;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlagBlockTile;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import static net.mehvahdjukaar.supplementaries.client.ModMaterials.FLAG_BASE_MATERIAL;

public class FlagBlockTileRenderer implements BlockEntityRenderer<FlagBlockTile, FlagBlockTileRenderer.State> {
    private static final int W = 24;
    private static final int H = 16;

    private final Minecraft minecraft = Minecraft.getInstance();
    private final SpriteGetter sprites;
    private final FlagBannerModel bannerModel;

    public FlagBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.bannerModel = new FlagBannerModel(context.bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
    }

    public static class FlagBannerModel extends Model<Unit> {

        private final ModelPart flag;

        public FlagBannerModel(ModelPart root) {
            super(root, RenderTypes::entitySolid);
            this.flag = root.getChild("flag");
        }

        @Override
        public void setupAnim(Unit state) {
            super.setupAnim(state);
            flag.xRot = (float) (0.5 * Math.PI);
            flag.yRot = (float) (1 * Math.PI);
            flag.zRot = (float) (0.5 * Math.PI);
            flag.y = -12;
            flag.x = 1.5f;
        }
    }

    public static class State extends BlockEntityRenderState {

        public Direction dir = Direction.NORTH;
        public BannerPatternLayers patterns = BannerPatternLayers.EMPTY;
        public DyeColor color = DyeColor.WHITE;
        public boolean asBanner;
        public boolean flat;
        public float bannerAng;
        public int segmentLen = W;
        public float[] angles = new float[W];
        public float windYaw = Float.NaN;
    }

    public static void submitBanner(FlagBannerModel model, SpriteGetter sprites, float ang, PoseStack poseStack,
                                    SubmitNodeCollector collector, int light, int overlay,
                                    BannerPatternLayers patterns, DyeColor baseColor) {
        poseStack.pushPose();
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        poseStack.mulPose(Axis.YP.rotationDegrees(0.05f * ang));
        BannerRenderer.submitPatterns(sprites, poseStack, collector, light, overlay, model, Unit.INSTANCE,
                true, baseColor, patterns, null);
        poseStack.popPose();
    }


    //flat no wave
    public static void submitPatterns(SpriteGetter sprites, PoseStack poseStack, SubmitNodeCollector collector,
                                      BannerPatternLayers patterns, int combinedLightIn, DyeColor baseColor) {
        submitPatterns(sprites, poseStack, collector, patterns, combinedLightIn, baseColor, new float[1], W,
                ClientConfigs.Blocks.FLAG_2D.get());
    }


    private static void submitPatterns(SpriteGetter sprites, PoseStack poseStack, SubmitNodeCollector collector,
                                       BannerPatternLayers list, int light, DyeColor baseColor,
                                       float[] angles, int segmentLen, boolean flat) {
        submitLayer(sprites, poseStack, collector, light, angles, segmentLen, FLAG_BASE_MATERIAL, true, baseColor, flat);

        for (BannerPatternLayers.Layer layer : list.layers()) {
            SpriteId material = ModMaterials.FLAG_MATERIALS.apply(layer.pattern().value());
            submitLayer(sprites, poseStack, collector, light, angles, segmentLen, material, false, layer.color(), flat);
        }
    }


    private static void submitLayer(SpriteGetter sprites, PoseStack poseStack, SubmitNodeCollector collector, int light,
                                    float[] angles, int segmentLen, SpriteId material,
                                    boolean solid, DyeColor dyeColor, boolean flat) {
        TextureAtlasSprite sprite = sprites.get(material);
        var rt = solid ? RenderTypes.entitySolid(sprite.atlasLocation()) : RenderTypes.bannerPattern(sprite.atlasLocation());

        int color = dyeColor.getTextureDiffuseColor();
        float b = ARGB.blue(color) / 255f;
        float g = ARGB.green(color) / 255f;
        float r = ARGB.red(color) / 255f;
        int lu = VertexUtil.lightU(light);
        int lv = VertexUtil.lightV(light);

        collector.submitCustomGeometry(poseStack, rt, (pose, buffer) -> {
            VertexConsumer builder = sprite.wrap(buffer);
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            float oldAng = 0;
            for (int dX = 0, k = 0; dX < W; dX += segmentLen, k++) {
                float ang = angles[k];
                renderCurvedSegment(builder, ps, ang, oldAng, dX, segmentLen, H, lu, lv, dX + segmentLen >= W, flat, solid, r, g, b);
                ps.mulPose(Axis.YP.rotationDegrees(ang));
                ps.translate(0, 0, segmentLen / 16f);
                ps.mulPose(Axis.YP.rotationDegrees(-ang));
                oldAng = ang;
            }
        });
    }

    private static void renderCurvedSegment(VertexConsumer builder, PoseStack matrixStack, float angle, float oldAng, int dX,
                                            int length, int height, int lu, int lv, boolean end,
                                            boolean flat, boolean solid, float r, float g, float b) {

        float textW = 32f;
        float textH = 16f;

        float u = dX / textW;
        float v = 0;
        float maxV = v + height / textH;
        float maxU = u + length / textW;
        float w = flat ? 0 : 1 / 16f;
        float hw = w / 2f;
        float l = length / 16f;
        float h = height / 16f;

        float pU = maxU - (1 / textW);
        float pV = maxV - w;
        float pV2 = w;

        //TODO: fix
        Quaternionf rot = Axis.YP.rotationDegrees(angle);
        Quaternionf oldRot = Axis.YP.rotationDegrees(oldAng);
        Quaternionf rotInc = Axis.YP.rotationDegrees(angle - oldAng);
        Quaternionf rotInv = Axis.YP.rotationDegrees(-angle);

        //correct
        int nx = 1;
        int nz = 0;
        int ny = 0;
        //0.4, 0.6

        //left
        matrixStack.pushPose();

        matrixStack.translate(hw, 0, 0);

        matrixStack.mulPose(oldRot);

        VertexUtil.vert(builder, matrixStack, 0, 0, 0, u, maxV, r, g, b, 1, lu, lv, nx, ny, nz);
        VertexUtil.vert(builder, matrixStack, 0, h, 0, u, v, r, g, b, 1, lu, lv, nx, ny, nz);

        //still slightly off but better than before
        matrixStack.mulPose(rotInc);
        matrixStack.translate(0, 0, l);


        VertexUtil.vert(builder, matrixStack, 0, h, 0, maxU, v, r, g, b, 1, lu, lv, nx, ny, nz);
        VertexUtil.vert(builder, matrixStack, 0, 0, 0, maxU, maxV, r, g, b, 1, lu, lv, nx, ny, nz);

        matrixStack.popPose();

        //right, drawn even when flat since these render types cull
        matrixStack.pushPose();

        matrixStack.translate(-hw, 0, 0);
        matrixStack.mulPose(oldRot);

        VertexUtil.vert(builder, matrixStack, 0, h, 0, u, v, r, g, b, 1, lu, lv, -nx, ny, nz);
        VertexUtil.vert(builder, matrixStack, 0, 0, 0, u, maxV, r, g, b, 1, lu, lv, -nx, ny, nz);

        matrixStack.mulPose(rotInc);
        matrixStack.translate(0, 0, l);

        VertexUtil.vert(builder, matrixStack, 0, 0, 0, maxU, maxV, r, g, b, 1, lu, lv, -nx, ny, nz);
        VertexUtil.vert(builder, matrixStack, 0, h, 0, maxU, v, r, g, b, 1, lu, lv, -nx, ny, nz);

        matrixStack.popPose();

        if (flat) return;

        //top
        matrixStack.pushPose();

        matrixStack.translate(hw, 0, 0);

        VertexUtil.vert(builder, matrixStack, 0, h, 0, u, v, r, g, b, 1, lu, lv, 0, 1, 0);
        matrixStack.translate(-w, 0, 0);
        VertexUtil.vert(builder, matrixStack, 0, h, 0, u, pV2, r, g, b, 1, lu, lv, 0, 1, 0);

        matrixStack.mulPose(rot);
        matrixStack.translate(0, 0, l);

        VertexUtil.vert(builder, matrixStack, 0, h, 0, maxU, pV2, r, g, b, 1, lu, lv, 0, 1, 0);
        matrixStack.mulPose(rotInv);
        matrixStack.translate(w, 0, 0);
        VertexUtil.vert(builder, matrixStack, 0, h, 0, maxU, v, r, g, b, 1, lu, lv, 0, 1, 0);

        matrixStack.popPose();

        //bottom
        matrixStack.pushPose();

        matrixStack.translate(-hw, 0, 0);

        VertexUtil.vert(builder, matrixStack, 0, 0, 0, u, pV, r, g, b, 1, lu, lv, 0, -1, 0);
        matrixStack.translate(w, 0, 0);
        VertexUtil.vert(builder, matrixStack, 0, 0, 0, u, maxV, r, g, b, 1, lu, lv, 0, -1, 0);

        matrixStack.mulPose(rot);
        matrixStack.translate(0, 0, l);

        VertexUtil.vert(builder, matrixStack, 0, 0, 0, maxU, maxV, r, g, b, 1, lu, lv, 0, -1, 0);
        matrixStack.mulPose(rotInv);
        matrixStack.translate(-w, 0, 0);
        VertexUtil.vert(builder, matrixStack, 0, 0, 0, maxU, pV, r, g, b, 1, lu, lv, 0, -1, 0);


        matrixStack.popPose();

        //end
        if (end) {
            matrixStack.pushPose();

            matrixStack.mulPose(rot);
            matrixStack.translate(0, 0, l);
            matrixStack.mulPose(rotInv);
            matrixStack.translate(-hw, 0, 0);

            VertexUtil.vert(builder, matrixStack, 0, h, 0, pU, v, r, g, b, 1, lu, lv, 0, 0, 1);
            VertexUtil.vert(builder, matrixStack, 0, 0, 0, pU, maxV, r, g, b, 1, lu, lv, 0, 0, 1);

            matrixStack.translate(w, 0, 0);

            VertexUtil.vert(builder, matrixStack, 0, 0, 0, maxU, maxV, r, g, b, 1, lu, lv, 0, 0, 1);
            VertexUtil.vert(builder, matrixStack, 0, h, 0, maxU, v, r, g, b, 1, lu, lv, 0, 0, 1);

            matrixStack.popPose();
        }
    }

    //in pixels. how far out cloth end can start and still sit fully inside the 2px square pole when turned
    private static float poleOffset(float yaw, float thickness) {
        float m = Math.abs(Mth.wrapDegrees(yaw)) % 90;
        float b = Math.min(m, 90 - m) * Mth.DEG_TO_RAD;
        return Math.min(1, (1 - thickness / 2 * Mth.sin(b)) / Mth.cos(b));
    }

    @VirtualOverride("neoforge")
    public AABB getRenderBoundingBox(FlagBlockTile tile) {
        if (WindHelper.hasWind()) return new AABB(tile.getBlockPos()).inflate(1.35, 0, 1.35);
        Direction dir = tile.getDirection();
        return new AABB(0.25, 0, 0.25, 0.75, 1, 0.75).expandTowards(
                dir.getStepX() * 1.35f, 0, dir.getStepZ() * 1.35f).move(tile.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FlagBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.dir = tile.getDirection();
        state.patterns = tile.getPatterns();
        state.color = tile.getColor();
        state.windYaw = tile.getWindYaw(partialTicks);

        long time = tile.getLevel().getGameTime();

        double l = ClientConfigs.Blocks.FLAG_WAVELENGTH.get();
        long period = (ClientConfigs.Blocks.FLAG_PERIOD.get());
        double wavyness = ClientConfigs.Blocks.FLAG_AMPLITUDE.get();
        double invdamping = ClientConfigs.Blocks.FLAG_AMPLITUDE_INCREMENT.get();

        BlockPos bp = tile.getBlockPos();
        if (WindHelper.hasWind()) {
            double windScale = Mth.clamp(0.5 + tile.getWindStrength() * 2.5, 0.5, 2);
            wavyness *= windScale;
            invdamping *= windScale;
        }
        //always from 0 to 1

        float t;
        if (WindHelper.hasWind()) {
            t = (float) Mth.frac((bp.getX() * 7L + bp.getZ() * 13L + tile.getWaveTime(partialTicks)) / period);
        } else {
            t = ((float) Math.floorMod(bp.getX() * 7L + bp.getZ() * 13L + time, period) + partialTicks) / ((float) period);
        }

        state.asBanner = ClientConfigs.Blocks.FLAG_BANNER.get();
        state.flat = ClientConfigs.Blocks.FLAG_2D.get();
        if (state.asBanner) {
            state.bannerAng = (float) ((wavyness + invdamping * W) * Mth.sin((float) (((W / l) - t * 2 * (float) Math.PI))));
        } else {
            boolean fancy = minecraft.options.graphicsPreset().get().ordinal() >= ClientConfigs.Blocks.FLAG_FANCINESS.get().ordinal();
            state.segmentLen = fancy ? 1 : W;
            for (int dX = 0, k = 0; dX < W; dX += state.segmentLen, k++) {
                state.angles[k] = (float) ((wavyness + invdamping * dX) * Mth.sin((float) ((dX / l) - t * 2 * (float) Math.PI)));
            }
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        //inset a bit so stacked flags pointing the same way dont z fight
        poseStack.translate(0.5, 0.001, 0.5);
        poseStack.scale(1, 0.998f, 1);
        float windYaw = state.windYaw;
        if (Float.isNaN(windYaw)) {
            poseStack.mulPose(RotHlpr.rot(state.dir.getOpposite()));
            poseStack.translate(0, 0, (1 / 16f));
        } else {
            poseStack.mulPose(Axis.YP.rotationDegrees(windYaw));
            float start = poleOffset(windYaw, (state.flat ? 0 : 1));
            poseStack.translate(0, 0, start / 16f);
            poseStack.scale(1, 1, (25 - start) / 24f);
        }

        if (state.asBanner) {
            submitBanner(bannerModel, sprites, state.bannerAng, poseStack, collector, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, state.patterns, state.color);
        } else {
            submitPatterns(sprites, poseStack, collector, state.patterns, state.lightCoords, state.color,
                    state.angles, state.segmentLen, state.flat);
        }

        poseStack.popPose();
    }

}
