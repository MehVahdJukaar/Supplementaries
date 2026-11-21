package net.mehvahdjukaar.supplementaries.client.renderers.entities.funny;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class JarredHeadLayer<M extends PlayerModel> extends RenderLayer<AvatarRenderState, M> {
    private final JarHeadModel model;

    public JarredHeadLayer(RenderLayerParent<AvatarRenderState, M> renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);
        this.model = new JarHeadModel(entityModelSet.bakeLayer(ClientRegistry.JAR_MODEL));
    }

    public static LayerDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 44)
                        .addBox(-5.0F, -2.0F, -5.0F, 10.0F, 10.0F, 10.0F)
                        .texOffs(40, 0)
                        .addBox(-3.0F, -4.001F, -3.0F, 6.0F, 3.0F, 6.0F)
                        .texOffs(0, 24)
                        .addBox(-4.0F, -1.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                , PartPose.ZERO);

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(42, 10)
                        .addBox(-3.0F, -2.999F, -1.5F, 6.0F, 3.0F, 3.0F, false)
                        .texOffs(45, 12).addBox(-2.0F, -2.999F, 1.5F, 4.0F, 3.0F, 1.0F, false)
                        .texOffs(40, 16).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 3.0F, false)
                        .texOffs(40, 20).addBox(-1.0F, 1.0F, 0.5F, 2.0F, 1.0F, 2.0F, false)
                , PartPose.offset(0.0F, 5.0F, 0.0F));

        head.addOrReplaceChild("left_eye", CubeListBuilder.create()
                        .texOffs(30, 6)
                        .addBox(-3.0F, -1.0F, -2.499F, 2.0F, 2.0F, 2.0F, false)
                , PartPose.ZERO);
        head.addOrReplaceChild("right_eye", CubeListBuilder.create()
                        .texOffs(30, 6)
                        .addBox(1.0F, 0.0F, -2.499F, 2.0F, 2.0F, 2.0F, false)
                , PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void submit(PoseStack matrixStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       AvatarRenderState state, float yRot, float xRot) {
        if (!PicklePlayer.hasJarHead(state)) return;

        matrixStack.pushPose();

        this.getParentModel().getHead().translateAndRotate(matrixStack);

        float g = 14 / 16f;
        matrixStack.scale(-g, -g, g);
        matrixStack.translate(-0.5, 0.5, -0.5);

        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);

        submitNodeCollector.submitModel(this.model, state, matrixStack, ModTextures.JAR_MAN, lightCoords,
                OverlayTexture.NO_OVERLAY, state.outlineColor, null);

        matrixStack.popPose();
    }

    private static class JarHeadModel extends Model<AvatarRenderState> {
        private final ModelPart head;
        private final ModelPart eyeLeft;
        private final ModelPart eyeRight;

        public JarHeadModel(ModelPart root) {
            super(root, RenderTypes::entityTranslucent);
            this.head = root.getChild("head");
            this.eyeLeft = head.getChild("left_eye");
            this.eyeRight = head.getChild("right_eye");
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            super.setupAnim(state);
            PicklePlayer.RenderData data = PicklePlayer.getRenderData(state);
            if (data != null) {
                this.head.yRot = data.jarHeadYRot();
                this.head.xRot = data.jarHeadXRot();
            }
            float ageInTicks = state.ageInTicks;

            this.head.y = 3.5f + Mth.sin((ageInTicks / 11 + state.walkAnimationPos / 5)) / 2.5f;

            eyeRight.x = Mth.cos(ageInTicks / 16f) / 4f;
            eyeRight.y = Mth.sin(ageInTicks / 7f) / 4f;

            eyeLeft.x = Mth.cos(ageInTicks / 12f) / 4f;
            eyeLeft.y = Mth.cos(ageInTicks / 7f) / 4f;
        }
    }
}
