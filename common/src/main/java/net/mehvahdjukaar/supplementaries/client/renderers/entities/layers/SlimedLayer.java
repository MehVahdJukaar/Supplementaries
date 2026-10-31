package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.IModelPartExtension;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.renderers.SlimedRenderTypes;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.EMFCompat;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;


public class SlimedLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {

    public static final ExtraEntityRenderDataKey<Overlay> SLIME_OVERLAY = ExtraEntityRenderDataKey.create(Supplementaries.res("slime_overlay"));

    public SlimedLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Nullable
    public static Overlay extractOverlay(LivingEntity entity, LivingEntityRenderState state, float partialTicks) {
        SlimedData data = ModData.SLIMED_DATA.getOrCreate(entity);
        float alpha = data.getAlpha(partialTicks);
        return alpha == 0 ? null : new Overlay(alpha, data.getType());
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state,
                       float yRot, float xRot) {

        Overlay overlay = SLIME_OVERLAY.get(state);

        if (overlay == null) return;

        int width = 64;
        int height = 64;
        M model = this.getParentModel();
        ModelPart modelPart = null;
        if (CompatHandler.EMF) {
            modelPart = EMFCompat.getFirstEMFModelPart(model);
        }
        if (modelPart == null) {
            modelPart = IModelPartExtension.getRootPart(model);
        }

        if (modelPart != null) {
            IModelPartExtension part = (IModelPartExtension) (Object) modelPart;
            height = part.moonlight$getTextHeight();
            width = part.moonlight$getTextWidth();
        }

        poseStack.pushPose();
        collector.submitModel(model, state, poseStack, SlimedRenderTypes.get(width, height, overlay.type()), packedLight,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                ARGB.color((int) (overlay.alpha() * 255F), 255, 255, 255), null, 0, null);
        poseStack.popPose();
    }

    public record Overlay(float alpha, SlimedData.Type type) {
    }
}
