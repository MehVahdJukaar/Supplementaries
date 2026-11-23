package net.mehvahdjukaar.supplementaries.client.screens.widgets;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigScreenExtensions;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.GlobeRenderData;
import net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.GlobeBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GlobeBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.moonlight.api.client.gui.FrameClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GlobeShowcaseWidget extends AbstractWidget {

    public static final ConfigScreenExtensions.Showcase SHOWCASE = new ConfigScreenExtensions.Showcase() {
        @Override
        public AbstractWidget create(String modId, int x, int y, int width, int maxHeight) {
            return new GlobeShowcaseWidget(x, y, width, maxHeight);
        }

        @Override
        public boolean replacesCarousel() {
            return false;
        }
    };

    private static final float GUI_TILT = 30f;
    private static final float GUI_YAW = 225f;
    private static final float GUI_SCALE = 0.625f;
    private static final float SLOT_FILL = 1.35f;
    private static final float MODEL_CENTER_Y = 0.4375f;
    private static final float DEG_PER_PIXEL = 2f;
    private static final float SECONDS_PER_TICK = 0.05f;
    private static final int DRAG_SLOP = 3;

    private final GlobeBlockTile tile;
    private final RandomSource random = RandomSource.create();
    private final GlobeRenderData defaultData;

    private float dragYaw;
    private float dragged;
    private float tickTimer;
    private final FrameClock clock = new FrameClock();

    public GlobeShowcaseWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.translatable("block.supplementaries.globe"));
        this.tile = new GlobeBlockTile(BlockPos.ZERO, ModRegistry.GLOBE.get().defaultBlockState());
        String version = PlatHelper.getModVersion(Supplementaries.MOD_ID);
        this.defaultData = GlobeManager.seededRenderData(version == null ? 0 : version.hashCode());
        this.tile.setRenderData(this.defaultData);
    }

    private void refreshRenderData() {
        GlobeRenderData owned = GlobeManager.supporterRenderData(Minecraft.getInstance().getUser().getName());
        this.tile.setRenderData(owned == null ? this.defaultData : owned);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        BlockEntityRenderer<GlobeBlockTile, GlobeBlockTileRenderer.State> renderer = Minecraft.getInstance()
                .getBlockEntityRenderDispatcher().getRenderer(this.tile);
        if (renderer == null) return;

        this.refreshRenderData();

        float slot = Math.min(this.width, this.height) * SLOT_FILL;

        var state = renderer.createRenderState();
        renderer.extractRenderState(this.tile, state, this.advance(), Vec3.ZERO, null);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        BlockState blockState = this.tile.getBlockState();
        int cx = this.getX() + this.width / 2;
        int cy = this.getY() + this.height / 2;
        int r = (int) slot;
        QuickPictureInPicture.submit(graphics, cx - r, cy - r, cx + r, cy + r, slot, Lighting.Entry.ITEMS_3D,
                (pose, collector) -> {
                    pose.mulPose(Axis.XP.rotationDegrees(GUI_TILT));
                    pose.mulPose(Axis.YP.rotationDegrees(GUI_YAW + this.dragYaw));
                    pose.scale(GUI_SCALE, GUI_SCALE, GUI_SCALE);
                    pose.translate(-0.5f, -MODEL_CENTER_Y, -0.5f);   // both renderers start from the block corner

                    RenderUtil.submitBlockModel(pose, collector, RenderUtil.getBlockModel(blockState), null, null, blockState,
                            random, true, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                    renderer.submit(state, pose, collector, new CameraRenderState());
                });
    }

    private float advance() {
        this.tickTimer += this.clock.advance();
        while (this.tickTimer >= SECONDS_PER_TICK) {
            this.tickTimer -= SECONDS_PER_TICK;
            this.tile.decaySpin();
        }
        return this.tickTimer / SECONDS_PER_TICK;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.dragged = 0;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        this.dragYaw += (float) dragX * DEG_PER_PIXEL;
        this.dragged += Math.abs((float) dragX) + Math.abs((float) dragY);
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        if (this.dragged > DRAG_SLOP) return;
        this.tile.spin();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.GLOBE_SPIN.get(),
                MthUtils.nextWeighted(this.random, 0.2f) + 0.9f, 0.65f));
    }

    @Override
    public void playDownSound(SoundManager handler) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getMessage());
    }
}
