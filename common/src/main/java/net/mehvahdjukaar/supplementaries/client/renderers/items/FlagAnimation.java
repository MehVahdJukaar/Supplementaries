package net.mehvahdjukaar.supplementaries.client.renderers.items;

import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public class FlagAnimation implements IThirdPersonAnimationProvider {

    @Override
    public Result poseArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
        boolean leftHand = arm == HumanoidArm.LEFT;
        holdPoleUp(leftHand ? model.leftArm : model.rightArm, state, leftHand ? -1 : 1);
        return Result.HANDLED;
    }

    private static void holdPoleUp(ModelPart arm, HumanoidRenderState state, int dir) {
        arm.xRot = -1.3F;
        arm.yRot = 0;
        //unbobs
        AnimationUtils.bobModelPart(arm, state.ageInTicks, -dir);
    }
}
