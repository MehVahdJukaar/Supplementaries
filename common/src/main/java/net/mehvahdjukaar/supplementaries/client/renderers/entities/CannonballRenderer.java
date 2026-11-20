package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.projectile.Projectile;

import static net.mehvahdjukaar.supplementaries.client.renderers.entities.ImprovedThrownItemRenderer.MIN_CAMERA_DISTANCE_SQUARED;

public class CannonballRenderer<T extends Projectile> extends EntityRenderer<T, CannonballRenderer.State> {
    private final ModelPart model;
    private final float scale;

    public CannonballRenderer(EntityRendererProvider.Context context, float scale) {
        super(context);
        this.model = context.bakeLayer(ClientRegistry.CANNONBALL_MODEL);
        this.scale = scale;
    }

    public static LayerDefinition createMesh() {
        MeshDefinition meshDefinition = new MeshDefinition();
        meshDefinition.getRoot().addOrReplaceChild("ball", CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.5F, -3.5F, -3.5F, 7, 7, 7),
                PartPose.ZERO);

        return LayerDefinition.create(meshDefinition, 32, 16);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.xRot = entity.getXRot(partialTicks);
        state.yRot = entity.getYRot(partialTicks);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.ageInTicks < 2 && state.distanceToCameraSq < MIN_CAMERA_DISTANCE_SQUARED) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight / 2, 0);

        poseStack.mulPose(Axis.YN.rotationDegrees(180 - state.yRot));
        poseStack.mulPose(Axis.XN.rotationDegrees(-state.xRot));

        poseStack.scale(scale, scale, scale);
        collector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ModTextures.CANNONBALL_TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);

    }

    public static class State extends EntityRenderState {

        public float xRot;
        public float yRot;
    }
}
