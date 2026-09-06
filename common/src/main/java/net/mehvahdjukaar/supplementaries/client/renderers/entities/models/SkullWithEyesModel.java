package net.mehvahdjukaar.supplementaries.client.renderers.entities.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public class SkullWithEyesModel extends SkullModel {
    private final Identifier eyesTexture;

    public SkullWithEyesModel(ModelPart root, Identifier eyesTexture) {
        super(root);
        this.eyesTexture = eyesTexture;
    }

    public void renderEyes(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int i) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.eyes(eyesTexture));
        this.renderToBuffer(poseStack, vertexConsumer, LightTexture.FULL_BRIGHT, i);
    }
}
