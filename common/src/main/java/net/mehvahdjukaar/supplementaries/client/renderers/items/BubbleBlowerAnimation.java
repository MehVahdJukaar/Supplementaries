package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BubbleBlowerAnimation implements IThirdPersonAnimationProvider, IFirstPersonAnimationProvider {

    @Override
    public Result poseArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
        if (!state.isUsingItem) return Result.PASS;
        this.animateHands(model, state, arm == HumanoidArm.LEFT);

        return Result.HANDLED;
    }


    private void animateHands(HumanoidModel<?> model, HumanoidRenderState state, boolean leftHand) {

        ModelPart mainHand = leftHand ? model.leftArm : model.rightArm;
        int dir = (leftHand ? -1 : 1);

        float cr = (state.isCrouching ? 0.3F : 0.0F);

        float headXRot = MthUtils.wrapRad(model.head.xRot);
        float headYRot = MthUtils.wrapRad(model.head.yRot);

        float pitch = Mth.clamp(headXRot, -1.6f, 0.8f) + 0.55f;
        mainHand.xRot = (float) (pitch - cr - Math.PI / 2f) - dir * 0.3f * headYRot;

        float yaw = 0.7f * dir;
        mainHand.yRot = Mth.clamp(-yaw * Mth.cos(pitch) + headYRot, -1.1f, 1.1f);
        mainHand.zRot = -yaw * Mth.sin(pitch);

        AnimationUtils.bobModelPart(mainHand, state.ageInTicks, -dir);
    }

    @Override
    public void animateItemFirstPerson(Player player, ItemStack stack, InteractionHand hand, HumanoidArm humanoidArm,
                                       PoseStack poseStack, float partialTicks, float v1, float v2, float v3) {
        //is using item
        if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
            //bow anim

            float timeLeft = stack.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTicks + 1.0F);
            float f12 = 1;

            if (f12 > 0.1F) {
                float f15 = Mth.sin((timeLeft - 0.1F) * 1.3F);
                float f18 = f12 - 0.1F;
                float f20 = f15 * f18;
                poseStack.translate(0, f20 * 0.004F, 0);
            }

            poseStack.translate(0, 0, f12 * 0.04F);
            poseStack.scale(1.0F, 1.0F, 1.0F + f12 * 0.2F);
        }
    }
}
