package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.EndermanSkullModel;
import net.mehvahdjukaar.supplementaries.common.block.tiles.EndermanSkullBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class EndermanSkullBlockTileRenderer implements BlockEntityRenderer<EndermanSkullBlockTile, EndermanSkullBlockTileRenderer.State> {

    private final EndermanSkullModel model;

    public EndermanSkullBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        model = new EndermanSkullModel(context.entityModelSet().bakeLayer(ClientRegistry.ENDERMAN_HEAD_MODEL));
    }

    public static class State extends BlockEntityRenderState {
        public final EndermanSkullModel.State model = new EndermanSkullModel.State();
        public Transformation transformation = Transformation.IDENTITY;
        @Nullable
        public Vector3f wallOffset;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EndermanSkullBlockTile blockEntity, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, breakProgress);
        BlockState blockState = blockEntity.getBlockState();
        state.wallOffset = null;

        if (blockState.getBlock() instanceof WallSkullBlock) {
            Direction direction = blockState.getValue(WallSkullBlock.FACING);
            state.transformation = SkullBlockRenderer.TRANSFORMATIONS.wallTransformation(direction);
            state.wallOffset = direction.step().mul(0.001f);
        } else {
            state.transformation = SkullBlockRenderer.TRANSFORMATIONS.freeTransformations(blockState.getValue(SkullBlock.ROTATION));
        }
        //state.model.animationPos = blockEntity.getMouthAnimation(partialTick);
        state.model.animationPos = blockEntity.getAnimation(partialTick);
        state.model.jaw = blockEntity.getMouthAnimation(partialTick);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        if (state.wallOffset != null) {
            var v = state.wallOffset;
            poseStack.translate(v.x(), v.y(), v.z());
        }
        poseStack.mulPose(state.transformation);

        collector.submitModel(model, state.model, poseStack, RenderTypes.entityCutout(ModTextures.ENDERMAN_HEAD),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        model.submitEyes(poseStack, collector, state.model);

        poseStack.popPose();
    }

}
