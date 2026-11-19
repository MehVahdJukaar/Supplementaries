package net.mehvahdjukaar.supplementaries.client.renderers.entities.models;

import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class EndermanSkullModel extends SkullWithEyesModel {
    private final ModelPart hat;

    public EndermanSkullModel(ModelPart modelPart) {
        super(modelPart, ModTextures.ENDERMAN_HEAD_EYES);
        this.hat = modelPart.getChild("hat");
    }

    //same as enderman. We do this because texture pack like to decapitate the enderman model. Looking at you, Fresh
    public static LayerDefinition createMesh() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.5F)), PartPose.ZERO);
        partDefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    public static class State extends SkullModelBase.State {
        public float jaw;
    }

    @Override
    public void setupAnim(SkullModelBase.State state) {
        super.setupAnim(state); //mouth anim is walk anim. we cant use it.
        this.hat.yRot = this.head.yRot;
        if (state instanceof State es) {
            this.head.y = es.jaw * -6;
            hat.y = 0;
        }
    }
}
