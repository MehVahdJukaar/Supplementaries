package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.blocks.ClockBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.ClockBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


public class ClockBlockTileRenderer implements BlockEntityRenderer<ClockBlockTile, ClockBlockTileRenderer.State> {

    public final ModelPart hourHand;
    public final ModelPart minuteHand;
    private final SpriteGetter sprites;

    public ClockBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        ModelPart model = context.bakeLayer(ClientRegistry.CLOCK_HANDS_MODEL);
        this.minuteHand = model.getChild("minute");
        this.hourHand = model.getChild("hour");
    }

    public static LayerDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hour", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, 0.0F, 0.0F, 1.0F, 5.0F, 0.0F),
                PartPose.offset(0, 24, 0));

        root.addOrReplaceChild("minute", CubeListBuilder.create()
                        .texOffs(2, 0)
                        .addBox(-0.5F, 0.0F, 0.0F, 1.0F, 6.0F, 0.0F),
                PartPose.offset(0, 24, 0));

        return LayerDefinition.create(mesh, 16, 16);
    }

    public static class State extends BlockEntityRenderState {

        public Direction dir = Direction.NORTH;
        public boolean twoFaced;
        public float hourRoll;
        public float minuteRoll;
    }

    @Override
    public State createRenderState() {
        return new State();
    }


    @Override
    public void extractRenderState(ClockBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.dir = tile.getDirection();
        state.twoFaced = tile.getBlockState().getValue(ClockBlock.TWO_FACED);
        state.hourRoll = tile.getRoll(partialTicks);
        state.minuteRoll = tile.getRollS(partialTicks);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        TextureAtlasSprite sprite = sprites.get(ModMaterials.CLOCK_HAND);

        poseStack.pushPose();
        poseStack.translate(0.5d, 0.5d, 0.5d);
        poseStack.mulPose(RotHlpr.rot(state.dir));
        poseStack.scale(-1, -1, 1);

        submitHands(state, poseStack, collector, sprite);
        if (state.twoFaced) {
            poseStack.mulPose(RotHlpr.Y180);
            submitHands(state, poseStack, collector, sprite);
        }

        poseStack.popPose();
    }

    private void submitHands(State state, PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite) {
        var renderType = RenderTypes.entityCutout(sprite.atlasLocation());
        //hours
        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(state.hourRoll));
        poseStack.translate(0, -1.5, -0.5 + 0.02083333);

        collector.submitModelPart(this.hourHand, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, sprite);

        poseStack.popPose();

        //minutes
        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(state.minuteRoll));
        poseStack.translate(0, -1.5, -0.5 + 0.04166667);

        collector.submitModelPart(minuteHand, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, sprite);

        poseStack.popPose();
    }

}