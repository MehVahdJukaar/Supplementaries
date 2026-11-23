package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.PlundererRenderer;
import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.parrot.Parrot;
import org.jetbrains.annotations.Nullable;

public class PlundererParrotOnShoulderLayer extends RenderLayer<PlundererRenderer.State, IllagerModel<PlundererRenderer.State>> {
    private final ParrotModel model;

    public PlundererParrotOnShoulderLayer(RenderLayerParent<PlundererRenderer.State, IllagerModel<PlundererRenderer.State>> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new ParrotModel(modelSet.bakeLayer(ModelLayers.PARROT));
    }

    public record ShoulderParrot(Parrot.Variant variant, boolean dancing) {
        @Nullable
        public static ShoulderParrot of(CompoundTag compoundTag) {
            var type = EntityType.byString(compoundTag.getStringOr("id", ""));
            if (type.isEmpty() || type.get() != EntityType.PARROT) {
                return null;
            }
            return new ShoulderParrot(Parrot.Variant.byId(compoundTag.getIntOr("Variant", 0)),
                    compoundTag.getBooleanOr("record_playing", false));
        }
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, PlundererRenderer.State state, float yRot, float xRot) {
        if (state.parrotLeft != null) {
            this.submitOnShoulder(poseStack, collector, lightCoords, state, state.parrotLeft, yRot, xRot, true);
        }
        if (state.parrotRight != null) {
            this.submitOnShoulder(poseStack, collector, lightCoords, state, state.parrotRight, yRot, xRot, false);
        }
    }

    private void submitOnShoulder(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, PlundererRenderer.State state,
                                  ShoulderParrot parrot, float yRot, float xRot, boolean leftShoulder) {
        poseStack.pushPose();
        poseStack.translate(leftShoulder ? 0.4F : -0.4F, state.isCrouching ? -1.3F : -1.5F, 0.0F);
        ParrotRenderState parrotState = new ParrotRenderState();
        parrotState.pose = (parrot.dancing) ? ParrotModel.Pose.PARTY : ParrotModel.Pose.ON_SHOULDER;
        parrotState.ageInTicks = state.ageInTicks;
        parrotState.walkAnimationPos = state.walkAnimationPos;
        parrotState.walkAnimationSpeed = state.walkAnimationSpeed;
        parrotState.yRot = yRot;
        parrotState.xRot = xRot;
        collector.submitModel(this.model, parrotState, poseStack, ParrotRenderer.getVariantTexture(parrot.variant),
                lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
    }
}
