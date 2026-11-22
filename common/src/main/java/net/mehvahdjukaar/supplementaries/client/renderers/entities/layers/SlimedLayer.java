package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.IModelPartExtension;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.renderers.SlimedRenderTypes;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.EMFCompat;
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

    public static final ExtraEntityRenderDataKey<Float> SLIME_ALPHA = ExtraEntityRenderDataKey.create(Supplementaries.res("slime_alpha"));

    public SlimedLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Nullable
    public static Float extractAlpha(LivingEntity entity, LivingEntityRenderState state, float partialTicks) {
        float alpha = SlimedData.getAlpha(entity, partialTicks);
        return alpha == 0 ? null : alpha;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state,
                       float yRot, float xRot) {

        Float alpha = SLIME_ALPHA.get(state);

        if (alpha == null) return;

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
        collector.submitModel(model, state, poseStack, SlimedRenderTypes.get(width, height), packedLight,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                ARGB.color((int) (alpha * 255F), 255, 255, 255), null, 0, null);
        poseStack.popPose();
    }
}
