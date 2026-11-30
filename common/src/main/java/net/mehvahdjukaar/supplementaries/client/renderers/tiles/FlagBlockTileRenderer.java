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
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

import java.util.function.Function;

import static net.mehvahdjukaar.supplementaries.client.ModMaterials.FLAG_BASE_MATERIAL;

public class FlagBlockTileRenderer implements BlockEntityRenderer<FlagBlockTile> {
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ModelPart bannerModel;

    public FlagBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart modelpart = context.bakeLayer(ModelLayers.BANNER);
        bannerModel = modelpart.getChild("flag");
    }

    public static void renderBanner(ModelPart bannerModel, float ang, PoseStack matrixStack, MultiBufferSource bufferSource, int light, int pPackedOverlay,
                                    BannerPatternLayers patterns, DyeColor baseColor) {
        matrixStack.pushPose();
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        matrixStack.mulPose(Axis.YP.rotationDegrees(0.05f * ang));
        bannerModel.xRot = (float) (0.5 * Math.PI);
        bannerModel.yRot = (float) (1 * Math.PI);
        bannerModel.zRot = (float) (0.5 * Math.PI);
        bannerModel.y = -12;
        bannerModel.x = 1.5f;
        BannerRenderer.renderPatterns(matrixStack, bufferSource, light, pPackedOverlay, bannerModel, ModelBakery.BANNER_BASE,
                true, baseColor, patterns);
        matrixStack.popPose();
    }

    public static void renderPatterns(PoseStack matrixStackIn, MultiBufferSource bufferIn, BannerPatternLayers patterns,
                                      int combinedLightIn, DyeColor baseColor) {
        int lu = VertexUtil.lightU(combinedLightIn);
        int lv = VertexUtil.lightV(combinedLightIn);

        renderPatterns(bufferIn, matrixStackIn, patterns, lu, lv, 0, 24, 16, 24,
                0, 0, baseColor, ClientConfigs.Blocks.FLAG_2D.get());
    }

    private static void renderPatterns(MultiBufferSource bufferIn, PoseStack poseStack, BannerPatternLayers list,
                                       int lu, int lv, int dX, int w, int h, int segmentLen,
                                       float ang, float oldAng, DyeColor baseColor, boolean flat) {

        renderLayer(bufferIn, poseStack, lu, lv, dX, w, h, segmentLen, ang, oldAng, FLAG_BASE_MATERIAL, true, baseColor, flat);

        for (BannerPatternLayers.Layer layer : list.layers()) {
            Material material = ModMaterials.FLAG_MATERIALS.apply(layer.pattern().value());
            DyeColor dyeColor = layer.color();
            renderLayer(bufferIn, poseStack, lu, lv, dX, w, h, segmentLen, ang, oldAng, material, false, dyeColor, flat);
        }
    }

    private static void renderLayer(MultiBufferSource bufferIn, PoseStack matrixStackIn, int lu, int lv, int dX, int w, int h,
                                    int segmentlen, float ang, float oldAng, Material material,
                                    boolean solid, DyeColor dyeColor, boolean flat) {
        if (material == null) {
            return;
        }
        //otherwise 2d flag zifghts like hell
        Function<ResourceLocation, RenderType> renderType;
        if (!solid) renderType = RenderType::entityNoOutline;
        else if (flat) renderType = RenderType::entityCutoutNoCull;
        else renderType = RenderType::entitySolid;
        VertexConsumer builder = material.buffer(bufferIn, renderType);

        matrixStackIn.pushPose();

        int color = dyeColor.getTextureDiffuseColor();
        float b = FastColor.ARGB32.blue(color) / 255f;
        float g = FastColor.ARGB32.green(color) / 255f;
        float r = FastColor.ARGB32.red(color) / 255f;

        renderCurvedSegment(builder, matrixStackIn, ang, oldAng, dX, segmentlen, h, lu, lv, dX + segmentlen >= w, flat, solid, r, g, b);

        matrixStackIn.popPose();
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

        //no cull, back reuses the same quad so patterns dont z fight with it
        if (flat) return;

        //right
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
    public void render(FlagBlockTile tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn,
                       int combinedOverlayIn) {

        BannerPatternLayers patterns = tile.getPatterns();


        int lu = VertexUtil.lightU(combinedLightIn);
        int lv = VertexUtil.lightV(combinedLightIn);

        int w = 24;
        int h = 16;

        poseStack.pushPose();
        //inset a bit so stacked flags pointing the same way dont z fight
        poseStack.translate(0.5, 0.001, 0.5);
        poseStack.scale(1, 0.998f, 1);
        float windYaw = tile.getWindYaw(partialTicks);
        if (Float.isNaN(windYaw)) {
            poseStack.mulPose(RotHlpr.rot(tile.getDirection().getOpposite()));
            poseStack.translate(0, 0, (1 / 16f));
        } else {
            poseStack.mulPose(Axis.YP.rotationDegrees(windYaw));
            float start = poleOffset(windYaw, (ClientConfigs.Blocks.FLAG_2D.get() ? 0 : 1));
            poseStack.translate(0, 0, start / 16f);
            poseStack.scale(1, 1, (25 - start) / 24f);
        }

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

        DyeColor color = tile.getColor();
        if (ClientConfigs.Blocks.FLAG_BANNER.get()) {
            float ang = (float) ((wavyness + invdamping * w) * Mth.sin((float) (((w / l) - t * 2 * (float) Math.PI))));
            renderBanner(bannerModel, ang, poseStack, bufferIn, combinedLightIn, combinedOverlayIn, patterns, color);
        } else {

            int segmentLen = (minecraft.options.graphicsMode().get().getId()) >= ClientConfigs.Blocks.FLAG_FANCINESS.get().ordinal() ? 1 : w;
            boolean flat = ClientConfigs.Blocks.FLAG_2D.get();
            float oldAng = 0;
            for (int dX = 0; dX < w; dX += segmentLen) {

                float ang = (float) ((wavyness + invdamping * dX) * Mth.sin((float) ((dX / l) - t * 2 * (float) Math.PI)));

                renderPatterns(bufferIn, poseStack, patterns, lu, lv, dX, w, h, segmentLen,
                        ang, oldAng, color, flat);
                poseStack.mulPose(Axis.YP.rotationDegrees(ang));
                poseStack.translate(0, 0, segmentLen / 16f);
                poseStack.mulPose(Axis.YP.rotationDegrees(-ang));
                oldAng = ang;
            }
        }

        poseStack.popPose();
    }

}