package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.PlundererRenderer;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public class PlundererItemInHandRenderer extends ItemInHandLayer<PlundererRenderer.State, IllagerModel<PlundererRenderer.State>> {
    private static final float X_ROT_MIN = -0.5235988F;
    private static final float X_ROT_MAX = 1.5707964F;


    public PlundererItemInHandRenderer(RenderLayerParent<PlundererRenderer.State, IllagerModel<PlundererRenderer.State>> renderer) {
        super(renderer);
    }

    @Override
    protected void submitArmWithItem(PlundererRenderer.State state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm,
                                     PoseStack poseStack, SubmitNodeCollector collector, int lightCoords) {
        if (state.isAggressive) {
            super.submitArmWithItem(state, item, itemStack, arm, poseStack, collector, lightCoords);
        } else if (state.isUsingSpyglass && arm == state.mainArm) {
            this.submitArmWithSpyglass(state, arm, poseStack, collector, lightCoords);
        }
    }

    private void submitArmWithSpyglass(PlundererRenderer.State state, HumanoidArm arm, PoseStack poseStack,
                                       SubmitNodeCollector collector, int combinedLight) {
        poseStack.pushPose();
        ModelPart modelPart = this.getParentModel().getHead();
        float f = modelPart.xRot;
        modelPart.xRot = Mth.clamp(modelPart.xRot, X_ROT_MIN, X_ROT_MAX);
        modelPart.translateAndRotate(poseStack);
        modelPart.xRot = f;
        CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
        boolean bl = arm == HumanoidArm.LEFT;
        poseStack.translate((bl ? -2.5F : 2.5F) / 16.0F, -0.0625F, 0.0F);
        state.spyglass.submit(poseStack, collector, combinedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
