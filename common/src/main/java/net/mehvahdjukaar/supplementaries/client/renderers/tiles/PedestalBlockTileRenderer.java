package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.GlobeRenderData;
import net.mehvahdjukaar.supplementaries.client.renderers.CapturedMobCache;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PedestalBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PedestalBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;


public class PedestalBlockTileRenderer implements BlockEntityRenderer<PedestalBlockTile, PedestalBlockTileRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public PedestalBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public boolean empty;
        public PedestalBlockTile.DisplayType type;
        public boolean onXAxis;
        public float spin;
        @Nullable
        public Component name;
        @Nullable
        public CageBlockTileRenderer.MobState crystal;
        @Nullable
        public GlobeRenderData globe;
    }

    public static void submitName(Component name, float h, PoseStack poseStack, SubmitNodeCollector collector,
                                  int combinedLightIn, CameraRenderState camera) {
        Minecraft mc = Minecraft.getInstance();

        int s = "Dinnerbone".equals(name.getString()) ? -1 : 1;
        poseStack.scale(s, s, 1);

        int i = 0;
        poseStack.pushPose();

        poseStack.translate(0, h, 0);
        poseStack.mulPose(camera.orientation);
        poseStack.scale(0.025F, -0.025F, -0.025F);
        float f1 = mc.options.getBackgroundOpacity(0.25F);
        int j = (int) (f1 * 255.0F) << 24;

        float f2 = (-mc.font.width(name) / 2f);

        collector.submitText(poseStack, f2, i, name.getVisualOrderText(), false, Font.DisplayMode.NORMAL,
                combinedLightIn, -1, j, 0);
        poseStack.popPose();
    }

    @VirtualOverride("neoforge")
    public AABB getRenderBoundingBox(PedestalBlockTile tile) {
        return new AABB(tile.getBlockPos()).expandTowards(0, 1, 0);
    }

    protected boolean canRenderName(ItemStack item, PedestalBlockTile tile, PedestalBlockTile.DisplayType type, Vec3 cameraPos) {
        if (Minecraft.renderNames() && item.has(DataComponents.CUSTOM_NAME) && !type.isGlobe()) {
            double d0 = cameraPos.distanceToSqr(tile.getBlockPos().getCenter());
            return d0 < 16 * 16;
        }
        return false;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PedestalBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.empty = tile.isEmpty();
        if (state.empty) {
            return;
        }

        var displayType = tile.getDisplayType();
        ItemStack stack = tile.getDisplayedItem();

        state.type = displayType;
        state.name = this.canRenderName(stack, tile, displayType, cameraPos) ? tile.getItem(0).getHoverName() : null;
        state.onXAxis = tile.getBlockState().getValue(PedestalBlock.AXIS) == Direction.Axis.X;
        state.crystal = null;
        state.globe = null;

        if (ClientConfigs.Blocks.PEDESTAL_SPECIAL.get()) {
            if (displayType == PedestalBlockTile.DisplayType.CRYSTAL) {
                state.crystal = CageBlockTileRenderer.extractMob(CapturedMobCache.getEndCrystal(tile.getLevel()),
                        1, 0, partialTicks, state.lightCoords);
                return;
            }

            if (ClientConfigs.Blocks.PEDESTAL_SPIN.get()) {
                int scale = (int) (ClientConfigs.Blocks.PEDESTAL_SPEED.get() * 360f);

                long time = tile.getLevel().getGameTime();
                float angle = (Math.floorMod(time, (long) scale) + partialTicks) / (float) scale;
                state.spin = (float) (angle * Math.PI * 10);
            }
            if (displayType.isGlobe()) {
                state.globe = GlobeManager.computeRenderData(false, stack.get(DataComponents.CUSTOM_NAME));
                return;
            }
        }

        if (MiscUtils.getFestivity().isAprilsFool()) stack = new ItemStack(Items.DIRT);
        itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.empty) {
            matrixStackIn.pushPose();
            matrixStackIn.translate(0.5, 1.125, 0.5);

            var displayType = state.type;

            if (state.name != null) {
                submitName(state.name, 0.875f, matrixStackIn, collector, state.lightCoords, camera);
            }
            matrixStackIn.scale(0.5f, 0.5f, 0.5f);
            matrixStackIn.translate(0, 0.25, 0);

            if (state.onXAxis) {
                matrixStackIn.mulPose(RotHlpr.Y90);
            }

            if (ClientConfigs.Blocks.PEDESTAL_SPECIAL.get()) {
                switch (displayType) {
                    case SWORD -> {
                        matrixStackIn.translate(0, -0.03125, 0);
                        matrixStackIn.scale(1.5f, 1.5f, 1.5f);
                        matrixStackIn.mulPose(RotHlpr.Z135);
                    }
                    case TRIDENT -> {
                        matrixStackIn.translate(0, 0.03125, 0);
                        matrixStackIn.scale(1.5f, 1.5f, 1.5f);
                        matrixStackIn.mulPose(RotHlpr.ZN45);
                    }
                    case CRYSTAL -> {
                        if (state.crystal != null) {
                            CageBlockTileRenderer.submitMob(state.crystal, matrixStackIn, collector, camera);
                        }
                        matrixStackIn.popPose();
                        return;
                    }
                    default -> {

                        if (ClientConfigs.Blocks.PEDESTAL_SPIN.get()) {
                            matrixStackIn.translate(0, 6 / 16f, 0);
                            matrixStackIn.scale(1.5f, 1.5f, 1.5f);

                            //BlockPos blockpos = tile.getPos();
                            //long blockoffset = (long) (blockpos.getX() * 7 + blockpos.getY() * 9 + blockpos.getZ() * 13);

                            //long time = System.currentTimeMillis();

                            //float tt = tile.getLevel().getGameTime() +partialTicks;
                            //float tt = tile.counter + partialTicks;

                            //float tt = ((float)Math.floorMod(tile.getLevel().getGameTime(), 1000L) + partialTicks) / 1000.0F;

                            //long t = blockoffset + time;

                            Quaternionf rotation = Axis.YP.rotation(state.spin);

                            matrixStackIn.mulPose(rotation);
                        }

                        if (displayType.isGlobe()) {
                            if (GlobeBlockTileRenderer.INSTANCE != null && state.globe != null) {

                                boolean sepia = displayType == PedestalBlockTile.DisplayType.SEPIA_GLOBE;

                                GlobeBlockTileRenderer.INSTANCE.submitGlobe(state.globe, matrixStackIn, collector,
                                        state.lightCoords, OverlayTexture.NO_OVERLAY, sepia, camera);
                            }
                            matrixStackIn.popPose();
                            return;
                        }
                    }
                }
            }


            state.item.submit(matrixStackIn, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

            matrixStackIn.popPose();
        }
    }


}