package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingSlidyBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SlidyBlockRenderer implements BlockEntityRenderer<MovingSlidyBlockEntity, SlidyBlockRenderer.State> {

    public SlidyBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static class State extends BlockEntityRenderState {

        @Nullable
        public BlockState moved;
        public BlockPos movedPos = BlockPos.ZERO;
        @Nullable
        public ClientLevel level;
        public float xOff;
        public float yOff;
        public float zOff;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MovingSlidyBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, breakProgress);
        state.moved = null;
        if (blockEntity.getLevel() instanceof ClientLevel level) {
            BlockState blockState = blockEntity.getMovedState();
            if (!blockState.isAir()) {
                state.moved = blockState;
                state.level = level;
                state.movedPos = blockEntity.getBlockPos().relative(blockEntity.getMovementDirection().getOpposite());
                state.xOff = blockEntity.getXOff(partialTick);
                state.yOff = blockEntity.getYOff(partialTick);
                state.zOff = blockEntity.getZOff(partialTick);
                return;
            }
        }

        Supplementaries.error();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.moved == null) return;

        poseStack.pushPose();
        poseStack.translate(state.xOff, state.yOff, state.zOff);

        RenderUtil.submitBlock(poseStack, collector, state.moved, state.level, state.movedPos, state.movedPos);

        poseStack.popPose();
    }

    @Override
    public int getViewDistance() {
        return 68;
    }
}
