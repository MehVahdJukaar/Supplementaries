package net.mehvahdjukaar.supplementaries.client.renderers.entities.models;

import net.mehvahdjukaar.supplementaries.common.block.tiles.StatueBlockTile;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Map;

public class StatueEntityModel extends Model<StatueEntityModel.State> {
    //biped
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart body;
    public final ModelPart rightArm;
    public final ModelPart leftArm;
    public final ModelPart rightLeg;
    public final ModelPart leftLeg;
    //player
    public final ModelPart leftSleeve;
    public final ModelPart rightSleeve;
    public final ModelPart leftPants;
    public final ModelPart rightPants;
    public final ModelPart jacket;
    //slim
    public final ModelPart rightArmS;
    public final ModelPart leftArmS;
    public final ModelPart leftSleeveS;
    public final ModelPart rightSleeveS;


    public static class State {
        public long ticks;
        public float partialTicks;
        public Direction dir = Direction.NORTH;
        public StatueBlockTile.StatuePose pose = StatueBlockTile.StatuePose.STANDING;
        public boolean waving;
        public boolean slim;
        public boolean showHead = true;
        public float capeTime;
    }

    public StatueEntityModel(BlockEntityRendererProvider.Context context) {
        this(context.bakeLayer(ModelLayers.PLAYER), context.bakeLayer(ModelLayers.PLAYER_SLIM));
    }

    private StatueEntityModel(ModelPart modelPart, ModelPart modelPartSlim) {
        super(new ModelPart(List.of(), Map.of("wide", modelPart, "slim", modelPartSlim)), RenderTypes::entityTranslucent);
        this.head = modelPart.getChild("head");
        //    this.hat = modelPart.getChild("hat");
        this.hat = this.head.getChild("hat");
        this.body = modelPart.getChild("body");
        this.rightArm = modelPart.getChild("right_arm");
        this.leftArm = modelPart.getChild("left_arm");
        this.rightLeg = modelPart.getChild("right_leg");
        this.leftLeg = modelPart.getChild("left_leg");
        this.leftSleeve = leftArm.getChild("left_sleeve");
        this.rightSleeve = rightArm.getChild("right_sleeve");
        this.leftPants = leftLeg.getChild("left_pants");
        this.rightPants = rightLeg.getChild("right_pants");
        this.jacket = body.getChild("jacket");

        //only arms come from this one
        modelPartSlim.getChild("head").visible = false;
        modelPartSlim.getChild("body").visible = false;
        modelPartSlim.getChild("right_leg").visible = false;
        modelPartSlim.getChild("left_leg").visible = false;
        this.rightArmS = modelPartSlim.getChild("right_arm");
        this.leftArmS = modelPartSlim.getChild("left_arm");
        this.leftSleeveS = leftArmS.getChild("left_sleeve");
        this.rightSleeveS = rightArmS.getChild("right_sleeve");
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        boolean slim = state.slim;

        head.visible = state.showHead;

        rightArmS.visible = slim;
        leftArmS.visible = slim;

        rightArm.visible = !slim;
        leftArm.visible = !slim;


        int d = (state.dir.getAxisDirection() == Direction.AxisDirection.NEGATIVE) ? -1 : 1;

        switch (state.pose) {
            case SWORD -> {
                this.leftLeg.xRot = 0f;
                this.rightLeg.xRot = 0f;
                this.leftArm.xRot = (float) (Math.PI / 10 * -4);
                this.leftArm.yRot = (float) (Math.PI / 10 * 1.5);
                this.rightArm.xRot = (float) (Math.PI / 10 * -4);
                this.rightArm.yRot = (float) (-Math.PI / 10 * 1.5);
            }
            case TOOL -> {
                this.leftLeg.xRot = 0f;
                this.rightLeg.xRot = 0f;
                this.leftArm.xRot = (float) (Math.PI / 10 * -3);
                this.leftArm.yRot = (float) (Math.PI / 10 * 1.5);
                this.rightArm.xRot = (float) (Math.PI / 10 * -3);
                this.rightArm.yRot = (float) (-Math.PI / 10 * 1.5);
            }
            case HOLDING, GLOBE, SEPIA_GLOBE -> {
                this.leftLeg.xRot = 0f;
                this.rightLeg.xRot = 0f;
                this.leftArm.xRot = (float) -(Math.PI / 4f);
                this.rightArm.xRot = (float) -(Math.PI / 4f);
                this.leftArm.yRot = 0;
                this.rightArm.yRot = 0;
            }
            case STANDING -> {
                this.leftLeg.xRot = (float) (Math.PI / 8f) * d;
                this.rightLeg.xRot = (float) (-Math.PI / 8f) * d;
                this.leftArm.xRot = (float) (-Math.PI / 8f) * d;
                this.rightArm.xRot = (float) (Math.PI / 8f) * d;
                this.leftArm.yRot = 0;
                this.rightArm.yRot = 0;
            }
            case CANDLE -> {
                this.leftLeg.xRot = 0f;
                this.rightLeg.xRot = 0f;
                this.leftArm.xRot = (float) -(Math.PI / 8f);
                this.rightArm.xRot = (float) -(Math.PI / 8f);
                this.leftArm.yRot = 0;
                this.rightArm.yRot = 0;
            }
        }


        if (state.waving) {
            this.rightArm.yRot = 0;
            this.rightArm.xRot = (float) (Math.PI);
            float f2 = ((float) Math.floorMod(state.ticks, 15L) + state.partialTicks) / 15.0F;
            this.rightArm.zRot = -0.5f - 0.5f * Mth.sin(((float) Math.PI * 2F) * f2);
        } else {
            this.rightArm.zRot = 0;
        }


        this.leftArmS.loadPose(this.leftArm.storePose());
        this.rightArmS.loadPose(this.rightArm.storePose());
    }

    public static class Cape extends Model<State> {
        private final ModelPart cloak;

        public Cape(BlockEntityRendererProvider.Context context) {
            this(context.bakeLayer(ModelLayers.PLAYER_CAPE).getChild("body").getChild("cape"));
        }

        private Cape(ModelPart cloak) {
            super(cloak, RenderTypes::entityTranslucent);
            this.cloak = cloak;
        }

        @Override
        public void setupAnim(State state) {
            super.setupAnim(state);
            this.cloak.xRot = (-0.04F + 0.01F * Mth.cos((float) (Math.PI * 2) * state.capeTime)) * (float) Math.PI;
            this.cloak.yRot = Mth.PI;
            this.cloak.z = 2;
        }
    }
}
