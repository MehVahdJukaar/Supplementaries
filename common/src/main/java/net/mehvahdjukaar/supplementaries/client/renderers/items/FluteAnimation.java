package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonSpecialItemRenderer;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class FluteAnimation implements IThirdPersonAnimationProvider,
        IThirdPersonSpecialItemRenderer, IFirstPersonAnimationProvider {

    private static float getMaxHeadXRot(float xRot) {
        return Mth.clamp(xRot, (-(float) Math.PI / 2.5F), ((float) Math.PI / 2F));
    }

    @Override
    public void animateItemFirstPerson(Player player, ItemStack stack, InteractionHand hand, HumanoidArm arm,
                                       PoseStack poseStack, float partialTicks, float pitch, float attackAnim, float handHeight) {

        //is using item
        if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
            //bow anim
            int mirror = player.getMainArm() == HumanoidArm.RIGHT ^ hand == InteractionHand.MAIN_HAND ? -1 : 1;

            poseStack.translate(-0.4 * mirror, 0.2, 0);

            float timeLeft = stack.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTicks + 1.0F);

            float sin = Mth.sin((timeLeft - 0.1F) * 1.3F);

            poseStack.translate(0, sin * 0.0038F, 0);
            poseStack.mulPose(Axis.ZN.rotationDegrees(90));

            poseStack.scale(1.0F * mirror, -1.0F * mirror, -1.0F);
        }
    }

    @Override
    public Result poseArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
        boolean isPlaying = state.isUsingItem && (state.useItemHand == InteractionHand.MAIN_HAND) == (arm == state.mainArm);
        if (!isPlaying) return Result.PASS;
        this.animateHands(model, state, arm == HumanoidArm.LEFT);
        return Result.HANDLED_BOTH_ARMS;
    }

    private void animateHands(HumanoidModel<?> model, HumanoidRenderState state, boolean leftHand) {

        ModelPart mainHand = leftHand ? model.leftArm : model.rightArm;
        ModelPart offHand = leftHand ? model.rightArm : model.leftArm;

        Vec3 bx = new Vec3(1, 0, 0);
        Vec3 by = new Vec3(0, 1, 0);
        Vec3 bz = new Vec3(0, 0, 1);

        float headXRot = MthUtils.wrapRad(model.head.xRot);
        float headYRot = MthUtils.wrapRad(model.head.yRot);

        //head rot + hand offset from flute
        float downFacingRot = Mth.clamp(headXRot, 0f, 0.8f);

        float xRot = getMaxHeadXRot(headXRot) - (state.isCrouching ? 1F : 0.0F)
                - 0.3f + downFacingRot * 0.5f;

        bx = bx.xRot(xRot);
        by = by.xRot(xRot);
        bz = bz.xRot(xRot);

        Vec3 armVec = new Vec3(0, 0, 1);

        float mirror = leftHand ? -1 : 1;

        //Rotate hand vector on y axis
        armVec = armVec.yRot(-0.99f * mirror);

        //change hand vector onto direction vector basis
        Vec3 newV = bx.scale(armVec.x).add(by.scale(armVec.y)).add(bz.scale(armVec.z));


        float yaw = (float) Math.atan2(-newV.x, newV.z);
        float len = (float) newV.length();

        float pitch = (float) Math.asin(newV.y / len);

        mainHand.yRot = (yaw + headYRot * 1.4f - 0.1f * mirror) - 0.5f * downFacingRot * mirror;
        mainHand.xRot = (float) (pitch - Math.PI / 2f);


        offHand.yRot = (float) Mth.clamp((MthUtils.wrapRad(mainHand.yRot) - 1 * mirror) * 0.2, -0.15, 0.15) + 1.1f * mirror;
        offHand.xRot = MthUtils.wrapRad(mainHand.xRot - 0.06f);


        //shoulder joint hackery
        float offset = leftHand ? -Mth.clamp(headYRot, -1, 0) :
                Mth.clamp(headYRot, 0, 1);

        mainHand.z = -offset * 0.95f;

        //hax. unbobs left arm
        AnimationUtils.bobModelPart(model.leftArm, state.ageInTicks, 1.0F);
        AnimationUtils.bobModelPart(model.rightArm, state.ageInTicks, -1.0F);
    }

    @Override
    public void renderThirdPersonItem(HumanoidModel<AvatarRenderState> parentModel, AvatarRenderState state, ItemStack stack,
                                      HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector collector, int light) {

        if (!stack.isEmpty()) {

            poseStack.pushPose();

            boolean leftHand = humanoidArm == HumanoidArm.LEFT;
            ItemStackRenderState itemState;
            boolean isPlaying = state.isUsingItem && (state.useItemHand == InteractionHand.MAIN_HAND) == (humanoidArm == state.mainArm);
            if (isPlaying) {
                parentModel.root().translateAndRotate(poseStack);
                ModelPart head = parentModel.getHead();

                //hax
                float oldRot = head.xRot;
                head.xRot = getMaxHeadXRot(MthUtils.wrapRad(oldRot));
                head.translateAndRotate(poseStack);
                head.xRot = oldRot;

                CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);

                poseStack.translate(0, -4.25 / 16f, -8.5 / 16f);
                if (leftHand) poseStack.mulPose(RotHlpr.XN90);

                Minecraft mc = Minecraft.getInstance();
                itemState = new ItemStackRenderState();
                mc.getItemModelResolver().updateForTopItem(itemState, stack, ItemDisplayContext.HEAD, mc.level, null, 0);
            } else {
                //default rendering
                parentModel.translateToHand(state, humanoidArm, poseStack);
                poseStack.mulPose(RotHlpr.XN90);
                poseStack.mulPose(RotHlpr.Y180);

                poseStack.translate((leftHand ? -1 : 1) / 16.0F, 0.125D, -0.625D);

                itemState = leftHand ? state.leftHandItemState : state.rightHandItemState;
            }

            //let the model handle it
            itemState.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);

            poseStack.popPose();
        }
    }

    //TODO: fix animation when shifting

}
