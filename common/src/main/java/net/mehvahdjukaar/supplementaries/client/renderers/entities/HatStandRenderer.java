package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.HatStandModel;
import net.mehvahdjukaar.supplementaries.common.entities.HatStandEntity;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.Rotations;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.phys.Vec3;

public class HatStandRenderer extends LivingEntityRenderer<HatStandEntity, HatStandRenderer.State, HatStandModel> {


    public HatStandRenderer(EntityRendererProvider.Context context) {
        super(context, new HatStandModel(context.bakeLayer(ClientRegistry.HAT_STAND_MODEL)), 0);
        //ModelPart modelPart = context.bakeLayer(ClientRegistry.HAT_STAND_MODEL_ARMOR);
        HatStandModel armor = new HatStandModel(context.bakeLayer(ClientRegistry.HAT_STAND_MODEL_ARMOR));
        this.addLayer(new HumanoidArmorLayer<>(this,
                new ArmorModelSet<>(armor, armor, armor, armor), context.getEquipmentRenderer()));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HatStandEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.yRot = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        state.noBasePlate = entity.isNoBasePlate();
        state.headPose = entity.getHeadPose();
        state.swingAngle = entity.swingAnimation.getAngle(partialTicks);

        state.wiggle = (entity.level().getGameTime() - entity.lastHit) + partialTicks;
        state.skibidiAnimation.copyFrom(entity.skibidiAnimation);
    }

    @Override
    protected void setupRotations(State state, PoseStack poseStack, float yBodyRot, float scale) {
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
        float f = state.wiggle;
        if (f < 5.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.sin(f / 1.5F * 3.1415927F) * 3.0F));
        }
    }

    @Override
    public Vec3 getRenderOffset(State state) {
        if (state.noBasePlate) return new Vec3(0, -1 / 16F, 0);
        return super.getRenderOffset(state);
    }

    @Override
    protected boolean shouldShowName(HatStandEntity entity, double distanceToCameraSq) {
        float f = entity.isCrouching() ? 32.0F : 64.0F;
        return (distanceToCameraSq < (f * f)) && entity.isCustomNameVisible();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ModTextures.HAT_STAND;
    }

    public static class State extends HumanoidRenderState {
        public boolean noBasePlate;
        public Rotations headPose = new Rotations(0, 0, 0);
        public float swingAngle;
        public float wiggle;
        public final AnimationState skibidiAnimation = new AnimationState();
    }
}
