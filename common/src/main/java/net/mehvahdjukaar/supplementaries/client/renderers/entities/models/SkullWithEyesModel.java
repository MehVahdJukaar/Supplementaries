package net.mehvahdjukaar.supplementaries.client.renderers.entities.models;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.resources.Identifier;

public class SkullWithEyesModel extends SkullModel {
    private final Identifier eyesTexture;

    public SkullWithEyesModel(ModelPart root, Identifier eyesTexture) {
        super(root);
        this.eyesTexture = eyesTexture;
    }

    public void submitEyes(PoseStack poseStack, SubmitNodeCollector collector, SkullModelBase.State state) {
        collector.submitModel(this, state, poseStack, RenderTypes.eyes(eyesTexture), LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 0, null);
    }
}
