package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingPulleyBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.client.renderer.blockentity.state.PistonHeadRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

// Basically based off vanilla piston head renderer
public class MovingPulleyRenderer implements BlockEntityRenderer<PistonMovingBlockEntity, MovingPulleyRenderer.State> {

    //vanilla one has its state type baked in so we cant extend it
    private final PistonHeadRenderer piston;

    public MovingPulleyRenderer(BlockEntityRendererProvider.Context context) {
        this.piston = new PistonHeadRenderer();
    }

    public static class State extends PistonHeadRenderState {

        @Nullable
        public BlockState leading;
        @Nullable
        public ClientLevel level;
        public BlockPos pos = BlockPos.ZERO;
        public float lx;
        public float ly;
        public float lz;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PistonMovingBlockEntity be, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        piston.extractRenderState(be, state, partialTick, cameraPos, breakProgress);
        state.leading = null;

        boolean isLastBlock = be instanceof MovingPulleyBlockEntity movingPulleyBE && movingPulleyBE.getLeadingState() != null;
        MovingPulleyBlockEntity movPulleyBE = isLastBlock ? (MovingPulleyBlockEntity) be : null;
        if (movPulleyBE != null) {
            BlockState leading = movPulleyBE.getLeadingState();
            if (leading != null && !leading.isAir() && movPulleyBE.getLevel() instanceof ClientLevel level) {
                Direction dir = be.getDirection();
                float progress = be.getProgress(partialTick);
                float adjustedProg = movPulleyBE.isExtendPhantom() ? (progress - 2.0F) : progress;
                state.leading = leading;
                state.level = level;
                state.pos = be.getBlockPos();
                state.lx = adjustedProg * dir.getStepX();
                state.ly = adjustedProg * dir.getStepY();
                state.lz = adjustedProg * dir.getStepZ();
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        piston.submit(state, pose, collector, camera);

        if (state.leading != null) {
            pose.pushPose();
            pose.translate(state.lx, state.ly, state.lz);
            RenderUtil.submitBlock(pose, collector, state.leading, state.level, state.pos, state.pos);
            pose.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return 68;
    }
}
