package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.IMobContainerProvider;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.MobContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CageBlockTileRenderer<T extends BlockEntity & IMobContainerProvider> implements BlockEntityRenderer<T, CageBlockTileRenderer.State> {

    public CageBlockTileRenderer(BlockEntityRendererProvider.Context context) {
    }

    public record MobState(EntityRenderState state, double x, double y, double z, float scale, float rot) {
    }

    public static class State extends BlockEntityRenderState {
        @Nullable
        public MobState mob;
    }

    public static MobState extractMob(Entity mob, float scale, float rot, float partialTicks, int light) {
        double y = Mth.lerp(partialTicks, mob.yOld, mob.getY());
        double x = mob.getX();
        double z = mob.getZ();

        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(mob, partialTicks);
        state.shadowPieces.clear();
        state.shadowRadius = 0;
        state.lightCoords = light;

        return new MobState(state, relativeOffset(x), relativeOffset(y), relativeOffset(z), scale, rot);
    }


    public static void submitMob(MobState mob, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        matrixStack.translate(mob.x, mob.y, mob.z);

        matrixStack.mulPose(Axis.YP.rotationDegrees(-(int) mob.rot));

        matrixStack.scale(mob.scale, mob.scale, mob.scale);

        Minecraft.getInstance().getEntityRenderDispatcher().submit(mob.state, camera, 0, 0, 0, matrixStack, collector);
    }

    public static double relativeOffset(double pos) {
        if (pos < 0) return 1 + pos % 1;
        return pos % 1;
    }

    @Nullable
    public static MobState extractMob(Level level, BlockPos pos, MobContainer mobHolder, float partialTicks, int light, Direction dir) {
        Entity mob = mobHolder.getDisplayedMob(level, pos);
        if (mob != null && mobHolder.getData() instanceof MobContainer.MobData.Entity entityData) {
            return extractMob(mob, entityData.getScale(), dir.toYRot(), partialTicks, light);
        }
        return null;
    }

    @Override
    public int getViewDistance() {
        return 80;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.mob = extractMob(tile.getLevel(), tile.getBlockPos(), tile.getMobContainer(), partialTicks,
                state.lightCoords, tile.getDirection());
    }

    @Override
    public void submit(State state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.mob == null) return;
        matrixStackIn.pushPose();

        submitMob(state.mob, matrixStackIn, collector, camera);
        matrixStackIn.popPose();
    }
}
