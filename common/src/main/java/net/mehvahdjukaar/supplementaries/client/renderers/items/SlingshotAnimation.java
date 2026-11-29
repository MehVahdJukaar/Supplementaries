package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.items.SlingshotItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SlingshotAnimation implements IFirstPersonAnimationProvider, IThirdPersonAnimationProvider {

    //TODO: finish this
    @Override
    public Result poseArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
        if (state.isUsingItem) {
            if (arm == HumanoidArm.LEFT) {
                model.leftArm.yRot = MthUtils.wrapRad(0.1F + model.head.yRot);
                model.leftArm.xRot = MthUtils.wrapRad((-(float) Math.PI / 2F) + model.head.xRot);
            } else {
                model.rightArm.yRot = MthUtils.wrapRad(-0.1F + model.head.yRot);
                model.rightArm.xRot = MthUtils.wrapRad((-(float) Math.PI / 2F) + model.head.xRot);
            }
            return Result.HANDLED;
        }
        return Result.PASS;
    }

    @Override
    public void animateItemFirstPerson(Player entity, ItemStack stack, InteractionHand hand, HumanoidArm humanoidArm,
                                       PoseStack matrixStack, float partialTicks, float pitch, float attackAnim, float handHeight) {
        //is using item
        if (entity.isUsingItem() && entity.getUseItemRemainingTicks() > 0 && entity.getUsedItemHand() == hand) {
            //bow anim

            float useDuration = stack.getUseDuration(entity) - (entity.getUseItemRemainingTicks() - partialTicks + 1.0F);

            float power = SlingshotItem.getPowerForTime(useDuration, stack, entity);

            if (power > 0.1F) {
                float f15 = Mth.sin((useDuration - 0.1F) * 1.3F);
                float f18 = power - 0.1F;
                float f20 = f15 * f18;
                matrixStack.translate(0, f20 * 0.004F, 0);
            }

            matrixStack.translate(0, 0, power * 0.04F);
            matrixStack.scale(1.0F, 1.0F, 1.0F + power * 0.2F);
        }
    }
}
