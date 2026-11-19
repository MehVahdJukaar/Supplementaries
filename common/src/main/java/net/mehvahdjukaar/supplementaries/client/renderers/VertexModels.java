package net.mehvahdjukaar.supplementaries.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.color.ColorHelper;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class VertexModels {

    public static int setColorForAge(float age, float phase) {
        float a = (age + phase) % 1;
        float[] col = ColorHelper.getBubbleColor(a);
        return ARGB.color(255, (int) (col[0] * 255), (int) (col[1] * 255), (int) (col[2] * 255));
    }

    public static float getBubbleTime(BlockPos pos, @Nullable Level level, float partialTicks) {
        long t = level == null ? System.currentTimeMillis() / 50 : level.getGameTime();
        return (Math.floorMod((pos.getX() * 7L + pos.getY() * 9L + pos.getZ() * 13L) + t, 100L) + partialTicks) / 100.0f;
    }

    public static void renderBubble(VertexConsumer builder, PoseStack.Pose pose, TextureAtlasSprite sprite,
                                    int combinedLightIn, float time) {
        builder = sprite.wrap(builder);

        int lu = VertexUtil.lightU(combinedLightIn);
        int lv = VertexUtil.lightV(combinedLightIn);
        float minU = 0;
        float minV = 0;
        float maxU = 1;
        float maxV = 1;

        float w = 1;

        // w = (1-Mth.sin((float) (time*Math.PI*2)));

        int cUnw = setColorForAge(time, 0);
        int cUne = setColorForAge(time, 0.15f);
        int cUse = setColorForAge(time, 0.55f);
        int cUsw = setColorForAge(time, 0.35f);


        int cDnw = setColorForAge(time, 0.45f);
        int cDne = setColorForAge(time, 0.85f);
        int cDse = setColorForAge(time, 1);
        int cDsw = setColorForAge(time, 0.65f);


        float amp = (float) (ClientConfigs.Blocks.BUBBLE_BLOCK_WOBBLE.get() / 10f);
        w = w - 2 * amp;
        //long time = System.currentTimeMillis();
        float unw = amp * Mth.cos(((float) Math.PI * 2F) * (time + 0));
        float une = amp * Mth.cos(((float) Math.PI * 2F) * (time + 0.25f));
        float use = amp * Mth.cos(((float) Math.PI * 2F) * (time + 0.5f));
        float usw = amp * Mth.cos(((float) Math.PI * 2F) * (time + 0.75f));

        float dnw = use;
        float dne = usw;
        float dse = unw;
        float dsw = une;

        float l = w / 2f;

        //addQuadTop(builder, poseStack, -l+dx1, w, l, l, w, -l, minU, minV, maxU, maxV2, r, g, b, a, lu, lv, 0, 1, 0);
        //top
        vert(builder, pose, -l - usw, l + usw, l + usw, minU, maxV, cUsw, lu, lv, 0, 1, 0);
        vert(builder, pose, l + use, l + use, l + use, maxU, maxV, cUse, lu, lv, 0, 1, 0);
        vert(builder, pose, l + une, l + une, -l - une, maxU, minV, cUne, lu, lv, 0, 1, 0);
        vert(builder, pose, -l - unw, l + unw, -l - unw, minU, minV, cUnw, lu, lv, 0, 1, 0);


        //addQuadTop(builder, poseStack, -l, 0, -l, l, 0, l, minU, minV, maxU, maxV2, r5, g5, b5, a, lu, lv, 0, -1, 0);
        //bottom
        vert(builder, pose, -l - dnw, -l - dnw, -l - dnw, minU, maxV, cDnw, lu, lv, 0, -1, 0);
        vert(builder, pose, l + dne, -l - dne, -l - dne, maxU, maxV, cDne, lu, lv, 0, -1, 0);
        vert(builder, pose, l + dse, -l - dse, l + dse, maxU, minV, cDse, lu, lv, 0, -1, 0);
        vert(builder, pose, -l - dsw, -l - dsw, l + dsw, minU, minV, cDsw, lu, lv, 0, -1, 0);

        // north z-
        // x y z u v r g b a lu lv
        //addQuadSide(builder, poseStack, l, 0, -l, -l, w, -l, minU, minV, maxU, maxV, r8, g8, b8, a, lu, lv, 0, 0, 1);
        vert(builder, pose, l + dne, -l - dne, -l - dne, minU, maxV, cDne, lu, lv, 0, 0, -1);
        vert(builder, pose, -l - dnw, -l - dnw, -l - dnw, maxU, maxV, cDnw, lu, lv, 0, 0, -1);
        vert(builder, pose, -l - unw, l + unw, -l - unw, maxU, minV, cUnw, lu, lv, 0, 0, -1);
        vert(builder, pose, l + une, l + une, -l - une, minU, minV, cUne, lu, lv, 0, 0, -1);
        // west
        //addQuadSide(builder, poseStack, -l, 0, -l, -l, w, l, minU, minV, maxU, maxV, r6, g6, b6, a, lu, lv, -1, 0, 0);
        vert(builder, pose, -l - dnw, -l - dnw, -l - dnw, minU, maxV, cDnw, lu, lv, -1, 0, 0);
        vert(builder, pose, -l - dsw, -l - dsw, l + dsw, maxU, maxV, cDsw, lu, lv, -1, 0, 0);
        vert(builder, pose, -l - usw, l + usw, l + usw, maxU, minV, cUsw, lu, lv, -1, 0, 0);
        vert(builder, pose, -l - unw, l + unw, -l - unw, minU, minV, cUnw, lu, lv, -1, 0, 0);
        // south
        //addQuadSide(builder, poseStack, -l, 0, l, l, w, l, minU, minV, maxU, maxV, r8, g8, b8, a, lu, lv, 0, 0, -1);
        vert(builder, pose, -l - dsw, -l - dsw, l + dsw, minU, maxV, cDsw, lu, lv, 0, 0, 1);
        vert(builder, pose, l + dse, -l - dse, l + dse, maxU, maxV, cDse, lu, lv, 0, 0, 1);
        vert(builder, pose, l + use, l + use, l + use, maxU, minV, cUse, lu, lv, 0, 0, 1);
        vert(builder, pose, -l - usw, l + usw, l + usw, minU, minV, cUsw, lu, lv, 0, 0, 1);
        // east
        //addQuadSide(builder, poseStack, l, 0, l, l, w, -l, minU, minV, maxU, maxV, r6, g6, b6, a, lu, lv, 1, 0, 0);
        vert(builder, pose, l + dse, -l - dse, l + dse, minU, maxV, cDse, lu, lv, 1, 0, 0);
        vert(builder, pose, l + dne, -l - dne, -l - dne, maxU, maxV, cDne, lu, lv, 1, 0, 0);
        vert(builder, pose, l + une, l + une, -l - une, maxU, minV, cUne, lu, lv, 1, 0, 0);
        vert(builder, pose, l + use, l + use, l + use, minU, minV, cUse, lu, lv, 1, 0, 0);
    }

    public static void vert(VertexConsumer builder, PoseStack.Pose pose,
                            float x, float y, float z,
                            float u, float v,
                            int color,
                            int lu, int lv, float nx, float ny, float nz) {
        //not chained because of MC263524
        builder.addVertex(pose, x, y, z);
        builder.setColor(color);
        builder.setUv(u, v);
        builder.setUv1(0, 10);
        builder.setUv2(lu, lv);
        builder.setNormal(pose, nx, ny, nz);
    }


    //RendererUtil.renderFish(builder, matrixStackIn, wo, ho, fishType,240 , combinedOverlayIn);


    public static void submitFish(PoseStack poseStack, SubmitNodeCollector collector, float wo, float ho, int fishType, int combinedLightIn) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(ModMaterials.FISHIES);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(sprite.atlasLocation()), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            renderFish(sprite.wrap(buffer), ps, wo, ho, fishType, combinedLightIn);
        });
    }

    public static void renderFish(VertexConsumer builder, PoseStack poseStack, float wo, float ho, int fishType, int combinedLightIn) {
        int textW = 64;
        int textH = 32;
        int fishW = 5;
        int fishH = 4;
        int fishv = fishType % (textH / fishH);
        int fishu = fishType / (textH / fishH);

        float w = fishW / (float) textW;
        float h = fishH / (float) textH;
        float hw = 4 * w / 2f;
        float hh = 2 * h / 2f;
        int lu = VertexUtil.lightU(combinedLightIn);
        int lv = VertexUtil.lightV(combinedLightIn);

        float minu = fishu * w;
        float minv = fishv * h;
        float maxu = 1 * w + minu;
        float maxv = 1 * h + minv;


        for (int k = 0; k < 2; k++) {
            for (int j = 0; j < 2; j++) {
                VertexUtil.vert(builder, poseStack, hw - Math.abs(wo / 2), -hh + ho, +wo, minu, maxv, 1, 1, 1, 1, lu, lv, 0, 1, 0);
                VertexUtil.vert(builder, poseStack, -hw + Math.abs(wo / 2), -hh + ho, -wo, maxu, maxv, 1, 1, 1, 1, lu, lv, 0, 1, 0);
                VertexUtil.vert(builder, poseStack, -hw + Math.abs(wo / 2), hh + ho, -wo, maxu, minv, 1, 1, 1, 1, lu, lv, 0, 1, 0);
                VertexUtil.vert(builder, poseStack, hw - Math.abs(wo / 2), hh + ho, +wo, minu, minv, 1, 1, 1, 1, lu, lv, 0, 1, 0);
                poseStack.mulPose(RotHlpr.Y180);
                float temp = minu;
                minu = maxu;
                maxu = temp;
            }
            lu = 240;
            minu += (1 / 2f);
            maxu += (1 / 2f);

        }
    }


    public static void renderDebugLine(PoseStack pose, MultiBufferSource bufferSource,
                                       int color, Vector3f forward) {
        renderDebugLine(pose, bufferSource, color, forward.x, forward.y, forward.z);
    }

    public static void renderDebugLine(PoseStack pose, MultiBufferSource buffer,
                                       int color, float x, float y, float z) {
        var vc = buffer.getBuffer(RenderType.lines());

        PoseStack.Pose last = pose.last();
        vc.addVertex(last, 0.0F, 0, 0.0F)
                .setColor(color)
                .setNormal(last, 0, 1, 0);
        vc.addVertex(last, x, y, z)
                .setColor(color)
                .setNormal(last, 0, 1, 0);

    }

}
