package net.mehvahdjukaar.supplementaries.client.renderers.entities.funny;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;


public class PickleModel extends PlayerModel {
    public PickleModel(ModelPart modelPart) {
        super(modelPart, false);
    }

    public static LayerDefinition createMesh() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false);
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 13, 0));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 2)
                        .addBox(-4.0F, -2.0F, -4.0F, 8.0F, 14.0F, 8.0F, false),
                PartPose.ZERO);

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(2, 18)
                        .addBox(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F, false)
                , PartPose.offset(5.0F, 2.5F, 0.0F));

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(16, 18)
                        .addBox(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F, false)
                , PartPose.offset(-5.0F, 2.5F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(0, 24)
                        .addBox(3.85F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, true)
                , PartPose.offset(-1.9F, 12.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(16, 24).addBox(-5.85F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, false)
                , PartPose.offset(1.9F, 12.0F, 0.0F));

        clearOverlays(root);
        return LayerDefinition.create(mesh, 32, 32);
    }

    public static void clearOverlays(PartDefinition root) {
        root.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.getChild("body").addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("left_sleeve", CubeListBuilder.create(), PartPose.ZERO);
        root.getChild("right_arm").addOrReplaceChild("right_sleeve", CubeListBuilder.create(), PartPose.ZERO);
        root.getChild("left_leg").addOrReplaceChild("left_pants", CubeListBuilder.create(), PartPose.ZERO);
        root.getChild("right_leg").addOrReplaceChild("right_pants", CubeListBuilder.create(), PartPose.ZERO);
    }

    @Override
    public void translateToHand(AvatarRenderState state, HumanoidArm handSide, PoseStack matrixStack) {
        this.root().translateAndRotate(matrixStack);
        ModelPart arm = this.getArm(handSide);

        float f = (float) (handSide == HumanoidArm.RIGHT ? 1 : -1);
        arm.x += f;
        arm.y -= 1;
        arm.z += 1;
        arm.translateAndRotate(matrixStack);
        arm.x -= f;
        arm.y += 1;
        arm.z -= 1;
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        boolean c = state.isCrouching;
        if (c) {
            this.body.resetPose();
            this.head.resetPose();
        }
        this.body.visible = true;
        this.leftArm.visible = !c;
        this.rightArm.visible = !c;
        this.leftLeg.visible = !c;
        this.rightLeg.visible = !c;
        this.head.visible = !c;

        if (state.swimAmount > 0 && state.isVisuallySwimming) {
            this.body.yRot = Mth.rotLerpRad(state.walkAnimationPos, this.body.yRot, (-(float) Math.PI / 30F));
        } else if (state.isFallFlying) {
            float inclination = state.fallFlyingScale();
            leftArm.xRot = inclination * (float) Math.PI;
            rightArm.xRot = inclination * (float) Math.PI;
        }

        this.root().y += state.isPassenger ? -8 : 8;
        //float f = (MathHelper.rotLerp(limbSwingAmount, player.yBodyRotO, player.yBodyRot))%360;
        //this.body.yRot = -f / (180F / (float) Math.PI);
    }


    public static class ArmorModel extends HumanoidModel<AvatarRenderState> {

        public ArmorModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            super.setupAnim(state);
            this.body.visible = false;
            this.leftArm.visible = false;
            this.rightArm.visible = false;
            this.leftLeg.visible = false;
            this.rightLeg.visible = false;
            this.head.loadPose(this.body.storePose());
            this.head.y = 13;
        }
    }


    public static class PickleArmor<M extends PlayerModel> extends HumanoidArmorLayer<AvatarRenderState, M, ArmorModel> {

        public PickleArmor(RenderLayerParent<AvatarRenderState, M> renderer, ArmorModelSet<ArmorModel> models, EquipmentLayerRenderer equipmentRenderer) {
            super(renderer, models, equipmentRenderer);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
            if (state.isCrouching) return;
            super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
        }
    }


    public static class PickleElytra<M extends PlayerModel> extends WingsLayer<AvatarRenderState, M> {
        public PickleElytra(RenderLayerParent<AvatarRenderState, M> renderer, EntityModelSet modelSet, EquipmentLayerRenderer equipmentRenderer) {
            super(renderer, modelSet, equipmentRenderer);
        }

        @Override
        public void submit(PoseStack matrixStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
            if (state.isCrouching) return;
            matrixStack.pushPose();
            matrixStack.translate(0, 0.625, 0.09375);
            matrixStack.scale(0.625f, 0.625f, 0.625f);

            super.submit(matrixStack, submitNodeCollector, lightCoords, state, yRot, xRot);
            matrixStack.popPose();
        }
    }
}
