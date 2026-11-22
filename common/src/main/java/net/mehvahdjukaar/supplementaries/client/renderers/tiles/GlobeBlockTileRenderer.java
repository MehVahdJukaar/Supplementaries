package net.mehvahdjukaar.supplementaries.client.renderers.tiles;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.GlobeRenderData;
import net.mehvahdjukaar.supplementaries.client.renderers.NoiseRenderType;
import net.mehvahdjukaar.supplementaries.client.renderers.SphereRenderType;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GlobeBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.Map;


public class GlobeBlockTileRenderer implements BlockEntityRenderer<GlobeBlockTile, GlobeBlockTileRenderer.State> {

    public static GlobeBlockTileRenderer INSTANCE = null;
    private final Map<GlobeManager.Model, ModelPart> models = new EnumMap<>(GlobeManager.Model.class);
    private final boolean noise;

    public GlobeBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart model = context.bakeLayer(ClientRegistry.GLOBE_BASE_MODEL);
        models.put(GlobeManager.Model.GLOBE, model.getChild("globe"));
        ModelPart special = context.bakeLayer(ClientRegistry.GLOBE_SPECIAL_MODEL);
        models.put(GlobeManager.Model.FLAT, special.getChild("flat"));
        models.put(GlobeManager.Model.SNOW, special.getChild("snow"));
        models.put(GlobeManager.Model.SHEARED, special.getChild("sheared"));
        INSTANCE = this;
        this.noise = MiscUtils.getFestivity().isAprilsFool();

    }

    public static LayerDefinition createBaseMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("globe", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -28.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0, 24, 0));

        return LayerDefinition.create(mesh, 32, 16);
    }

    public static LayerDefinition createSpecialMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("flat", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -28.0F, -4.0F, 8.0F, 4.0F, 8.0F)
                        .texOffs(0, 13)
                        .addBox(-4.0F, -24.0F, -4.0F, 8.0F, 2.0F, 8.0F)
                        .texOffs(4, 23)
                        .addBox(-3.0F, -22.0F, -3.0F, 6.0F, 1.0F, 6.0F)
                        .texOffs(8, 24)
                        .addBox(-2.0F, -21.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0, 24, 0));

        root.addOrReplaceChild("sheared", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -28.0F, -4.0F, 8.0F, 8.0F, 4.0F)
                        .texOffs(0, 12)
                        .addBox(0.0F, -28.0F, 0.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(0, 24, 0));

        PartDefinition snow = root.addOrReplaceChild("snow", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -28.0F, -4.0F, 8.0F, 5.0F, 8.0F)
                        .texOffs(0, 14)
                        .addBox(-4.0F, -23.0F, -4.0F, 8.0F, 1.0F, 8.0F)
                        .texOffs(4, 16)
                        .addBox(-3.0F, -22.0F, -3.0F, 6.0F, 1.0F, 6.0F)
                        .texOffs(0, 17)
                        .addBox(-2.0F, -24.0F, -2.0F, 4.0F, 1.0F, 4.0F)
                        .texOffs(0, 28)
                        .addBox(-1.0F, -25.975F, -1.0F, 2.0F, 2.0F, 2.0F)
                        .texOffs(12, 20)
                        .addBox(-1.0F, -21.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0, 24, 0));
        snow.addOrReplaceChild("roof_l", CubeListBuilder.create()
                        .texOffs(11, 27)
                        .addBox(0.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0, -25.9F, 0, 0, 0, 0.7854F));
        snow.addOrReplaceChild("roof_r", CubeListBuilder.create()
                        .texOffs(0, 27)
                        .addBox(-2.0F, -1.0F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0, -25.9F, 0, 0, 0, -0.7854F));


        return LayerDefinition.create(mesh, 32, 32);
    }

    public static Vector3f getPitchAndYaw(Matrix4f m) {
        // Forward vector (Z-)
        float m02 = m.m02(); // forward.x
        float m12 = m.m12(); // forward.y
        float m22 = m.m22(); // forward.z

        // Up vector (Y)
        float m01 = m.m01(); // up.x
        float m11 = m.m11(); // up.y
        float m21 = m.m21(); // up.z

        // Right vector (X)
        float m00 = m.m00(); // right.x
        float m10 = m.m10(); // right.y
        float m20 = m.m20(); // right.z

        float pitch = (float) Math.asin(-m12); // rotation around X

        float yaw, roll;

        if (Math.abs(m12) < 0.999f) {
            // Standard case
            yaw = (float) Math.atan2(m02, m22);  // rotation around Y
            roll = (float) Math.atan2(m10, m11);  // rotation around Z
        } else {
            // Gimbal lock case (pitch ~ ±90°)
            yaw = (float) Math.atan2(-m20, m00);
            roll = 0.0f;
        }

        return new Vector3f(pitch, yaw, roll);
    }

    private static void addSphereQuad(PoseStack.Pose pose, VertexConsumer consumer, float radius, int light, Quaternionf cameraRot) {
        Matrix4f matrix = pose.pose();

        Vector3f sphereRot = getPitchAndYaw(matrix);
        var spherePos = matrix.transformPosition(new Vector3f(0, 0, 0));

        matrix.setRotationYXZ(0, 0, 0);

        matrix.rotate(cameraRot);
        //matrix.translate(0, 0, 0.08f);

        Vector3f v1 = matrix.transformPosition(new Vector3f(radius, radius, 0));
        Vector3f centerRel1 = spherePos.sub(v1, new Vector3f());
        consumer.addVertex(v1.x, v1.y, v1.z)
                .setNormal(centerRel1.x, centerRel1.y, centerRel1.z) //sphere center
                .setColor(-1)
                .setLight(light);
        addExtraVec3f(consumer, sphereRot);

        Vector3f v2 = matrix.transformPosition(new Vector3f(-radius, radius, 0));
        Vector3f centerRel2 = spherePos.sub(v2, new Vector3f());
        consumer.addVertex(v2.x, v2.y, v2.z)
                .setNormal(centerRel2.x, centerRel2.y, centerRel2.z) //sphere center
                .setColor(-1)
                .setLight(light);
        addExtraVec3f(consumer, sphereRot);

        Vector3f v3 = matrix.transformPosition(new Vector3f(-radius, -radius, 0));
        Vector3f centerRel3 = spherePos.sub(v3, new Vector3f());
        consumer.addVertex(v3.x, v3.y, v3.z)
                .setNormal(centerRel3.x, centerRel3.y, centerRel3.z) //sphere center
                .setColor(-1)
                .setLight(light);
        addExtraVec3f(consumer, sphereRot);

        Vector3f v4 = matrix.transformPosition(new Vector3f(radius, -radius, 0));
        Vector3f centerRel4 = spherePos.sub(v4, new Vector3f());
        consumer.addVertex(v4.x, v4.y, v4.z)
                .setNormal(centerRel4.x, centerRel4.y, centerRel4.z) //sphere center
                .setColor(-1)
                .setLight(light);
        addExtraVec3f(consumer, sphereRot);

    }

    private static void addExtraVec3f(VertexConsumer consumer, Vector3f vec) {
        consumer.setUv(vec.x, vec.y);
        var shorts = floatToTwoShorts(vec.z);
        consumer.setUv1(shorts[0], shorts[1]);
    }

    public static short[] floatToTwoShorts(float value) {
        int bits = Float.floatToIntBits(value); // Step 1: convert float to raw int bits
        short high = (short) ((bits >>> 16) & 0xFFFF); // Step 2: high 16 bits
        short low = (short) (bits & 0xFFFF);          // Step 3: low 16 bits
        return new short[]{high, low};
    }

    public static class State extends BlockEntityRenderState {
        public GlobeRenderData data;
        public Direction dir = Direction.NORTH;
        public float rotation;
        public boolean sepia;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GlobeBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.data = tile.getRenderData();
        state.dir = tile.getDirection();
        state.rotation = tile.getRotation(partialTicks);
        state.sepia = tile.isSepia();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(RotHlpr.rot(state.dir));
        poseStack.translate(0, 0.0625, 0);
        poseStack.mulPose(RotHlpr.X22);
        poseStack.mulPose(Axis.YP.rotationDegrees(90 - state.rotation));

        this.submitGlobe(state.data, poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY,
                state.sepia, camera);

        poseStack.popPose();
    }

    public void submitGlobe(GlobeRenderData data, PoseStack poseStack, SubmitNodeCollector collector,
                            int light, int overlay, boolean isSepia, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(RotHlpr.X180);

        GlobeManager.Model globeModel = data.getModel(isSepia);

        RenderType renderType;
        int color = -1;

        if (globeModel == GlobeManager.Model.ROUND || (noise && isSepia)) {
            poseStack.mulPose(RotHlpr.Z180);
            //builder = buffer.getBuffer(SphereRenderType.RENDER_TYPE.apply(data.getTexture(isSepia)));

            renderType = SphereRenderType.RENDER_TYPE.apply(data.getTexture(isSepia));

            collector.submitCustomGeometry(poseStack, renderType, (pose, builder) ->
                    addSphereQuad(pose, builder, 0.65f, light, camera.orientation));
            poseStack.popPose();
            return;
        }

        if (noise) {
            double si = Math.sin(System.currentTimeMillis() / 8000.0) * 30;
            float v = (float) Mth.clamp(si, -0.5, 0.5);
            float c = (float) Mth.clamp(si, -2, 2);
            //noise shader reads its intensity from vertex alpha
            color = ARGB.colorFromFloat(Mth.cos(Mth.PI * c / 4f), 1, 1, 1);
            poseStack.scale(v + 0.5f + 0.01f, 1, 1);
            renderType = NoiseRenderType.RENDER_TYPE.apply(data.getTexture(isSepia));
        } else if (globeModel == GlobeManager.Model.FLAT) {
            poseStack.scale(0.01f, 1, 1);
            globeModel = GlobeManager.DEFAULT_DATA.getModel(isSepia);
            renderType = RenderTypes.entityCutout(GlobeManager.DEFAULT_DATA.getTexture(isSepia));
        } else {
            renderType = RenderTypes.entityCutout(data.getTexture(isSepia));
        }
        ModelPart model = this.models.get(globeModel);

        collector.submitModelPart(model, poseStack, renderType, light, overlay, null, color, null);
        poseStack.popPose();
    }

}