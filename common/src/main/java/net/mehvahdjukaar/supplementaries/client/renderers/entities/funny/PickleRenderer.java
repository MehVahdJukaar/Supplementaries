package net.mehvahdjukaar.supplementaries.client.renderers.entities.funny;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;

public class PickleRenderer extends LivingEntityRenderer<AbstractClientPlayer, AvatarRenderState, PickleModel> {

    public static PickleRenderer INSTANCE = null;

    public PickleRenderer(EntityRendererProvider.Context context) {
        super(context, new PickleModel(context.bakeLayer(ClientRegistry.PICKLE_MODEL)), 0);

        this.addLayer(new PlayerItemInHandLayer<>(this));

        this.addLayer(new PickleModel.PickleArmor<>(this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), PickleModel.ArmorModel::new),
                context.getEquipmentRenderer()));

        this.addLayer(new ArrowLayer<>(this, context));

        this.addLayer(new PickleModel.PickleElytra<>(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new BeeStingerLayer<>(this, context));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
    }

    @Override
    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return ModTextures.SEA_PICKLE_RICK;
    }

    @Override
    protected void scale(AvatarRenderState state, PoseStack stack) {
        stack.scale(0.5f, 0.5f, 0.5f);
    }

    @Override
    public void submit(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        PicklePlayer.RenderData data = PicklePlayer.getRenderData(state);
        if (data != null && data.crouching()) {
            float f = (state.bodyRot + data.crouchYRot()) % 360;
            poseStack.mulPose(Axis.YP.rotationDegrees(f));
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public Vec3 getRenderOffset(AvatarRenderState state) {
        return new Vec3(0.0D, -0.25D, 0.0D);
    }

    @Override
    protected void submitNameDisplay(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.isCrouching) return;
        super.submitNameDisplay(state, poseStack, submitNodeCollector, camera);
    }

    //same as vanilla
    @Override
    protected void setupRotations(AvatarRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        float swimAmount = state.swimAmount;
        float xRot = state.xRot;
        if (state.isFallFlying) {
            super.setupRotations(state, poseStack, bodyRot, entityScale);
            float scale = state.fallFlyingScale();
            if (!state.isAutoSpinAttack) {
                poseStack.mulPose(Axis.XP.rotationDegrees(scale * (-90.0F - xRot)));
            }

            if (state.shouldApplyFlyingYRot) {
                poseStack.mulPose(Axis.YP.rotation(state.flyingYRot));
            }
        } else if (swimAmount > 0.0F) {
            super.setupRotations(state, poseStack, bodyRot, entityScale);
            float targetXRot = state.isInWater ? -90.0F - xRot : -90.0F;
            float xAngle = Mth.lerp(swimAmount, 0.0F, targetXRot);
            poseStack.mulPose(Axis.XP.rotationDegrees(xAngle));
            if (state.isVisuallySwimming) {
                poseStack.translate(0.0D, -0.25, 0.25);
            }
        } else {
            //super.setupRotations(player, poseStack, bob, yBodyRot, partialTicks, scale);
            super.setupRotations(state, poseStack, bodyRot, entityScale);
        }
    }

}
