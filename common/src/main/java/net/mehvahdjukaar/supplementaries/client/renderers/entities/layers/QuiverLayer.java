package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class QuiverLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

    public static final ExtraEntityRenderDataKey<ItemStackRenderState> QUIVER = ExtraEntityRenderDataKey.create(Supplementaries.res("quiver"));

    private final Supplier<QuiverMode> quiverMode;

    public QuiverLayer(RenderLayerParent<S, M> parent, boolean isSkeleton) {
        super(parent);
        this.quiverMode = isSkeleton ? ClientConfigs.Items.QUIVER_SKELETON_RENDER_MODE : ClientConfigs.Items.QUIVER_RENDER_MODE;
    }

    @Nullable
    public static ItemStackRenderState extractQuiver(LivingEntity livingEntity, HumanoidRenderState state, float partialTicks) {
        if (!(livingEntity instanceof IQuiverEntity qe)) return null;

        ItemStack quiver;
        if (livingEntity instanceof Player) {
            quiver = qe.supplementaries$getQuiver();
            if (livingEntity.getMainHandItem() == quiver || livingEntity.getOffhandItem() == quiver) {
                return null;
            }
        } else {
            if (qe.supplementaries$hasQuiver()) {
                quiver = ModRegistry.QUIVER_ITEM.get().getDefaultInstance();
            } else return null;
        }
        if (quiver.isEmpty()) return null;

        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForLiving(item, quiver, ItemDisplayContext.HEAD, livingEntity);
        return item;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state, float yRot, float xRot) {
        QuiverMode mode = quiverMode.get();
        if (mode == QuiverMode.HIDDEN) return;
        ItemStackRenderState quiver = QUIVER.get(state);

        if (quiver != null) {

            poseStack.pushPose();

            this.getParentModel().body.translateAndRotate(poseStack);

            boolean flipped = state.mainArm == HumanoidArm.RIGHT;
            double o = 0.001; //to avoid z fight

            if (mode == QuiverMode.THIGH) {
                boolean hasArmor = HumanoidArmorLayer.shouldRender(state.legsEquipment, EquipmentSlot.LEGS);
                double offset = hasArmor ? ClientConfigs.Items.QUIVER_ARMOR_OFFSET.get() : 0;
                boolean sneaking = state.isCrouching;


                if (sneaking) {
                    poseStack.translate(0, -0.125, -0.275);
                }
                float old;
                o += (offset == -1 ? 3.5 / 16f : 3 / 16f + offset);
                if (flipped) {
                    old = this.getParentModel().leftLeg.xRot;
                    this.getParentModel().leftLeg.xRot = old * 0.3f;
                    this.getParentModel().leftLeg.translateAndRotate(poseStack);
                    this.getParentModel().leftLeg.xRot = old;
                    poseStack.translate(0, -1 / 16f, -2.5 / 16f);
                    poseStack.translate(o, 0, 0);

                } else {
                    old = this.getParentModel().rightLeg.xRot;
                    this.getParentModel().rightLeg.xRot = old * 0.3f;
                    this.getParentModel().rightLeg.translateAndRotate(poseStack);
                    this.getParentModel().rightLeg.xRot = old;
                    poseStack.translate(0, -1 / 16f, -2.5 / 16f);
                    poseStack.translate(-o, 0, 0);
                }

            } else {
                boolean hasArmor = HumanoidArmorLayer.shouldRender(state.chestEquipment, EquipmentSlot.CHEST);
                double offset = hasArmor ? ClientConfigs.Items.QUIVER_ARMOR_OFFSET.get() : 0;

                if (mode == QuiverMode.HIP) {
                    o += (offset == -1 ? 3.5 / 16f : 3 / 16f + offset);
                    poseStack.translate(0, 0.1, o);
                    poseStack.mulPose(Axis.YP.rotationDegrees(90));
                    if (flipped) poseStack.scale(-1, 1, -1);

                    poseStack.translate(0, 0.4, -3 / 16f);
                    poseStack.mulPose(Axis.XN.rotationDegrees(-22.5f));
                } else {
                    o += (offset == -1 ? 4 / 16f : 3 / 16f + offset);
                    poseStack.translate(0, 0.1, o);
                    poseStack.mulPose(Axis.YP.rotationDegrees(90));
                    if (flipped) poseStack.scale(-1, 1, -1);

                    poseStack.translate(0, 0, -0.125);
                }
            }
            quiver.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);

            poseStack.popPose();
        }
    }

    public enum QuiverMode {
        HIDDEN,
        BACK,
        HIP,
        THIGH
    }

}
