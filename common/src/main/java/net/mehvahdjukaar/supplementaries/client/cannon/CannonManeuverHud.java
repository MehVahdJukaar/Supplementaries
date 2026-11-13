package net.mehvahdjukaar.supplementaries.client.cannon;

import com.mojang.blaze3d.systems.RenderSystem;
import net.mehvahdjukaar.moonlight.api.entity.ITileEntityCarry;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ShootingMode;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CannonManeuverHud {

    public static final CannonManeuverHud INSTANCE = new CannonManeuverHud();
    protected final Minecraft mc;

    protected CannonManeuverHud() {
        this.mc = Minecraft.getInstance();
    }

    private static void renderTrajectoryIcons(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight) {
        // trajectory icons

        int iconLeft = screenWidth / 2 + 96;
        int iconTop = screenHeight - 22;
        int iconW = 14;
        Identifier tr = switch (CannonController.getShootingMode().ordinal()) {
            case 0 -> ModTextures.CANNON_TRAJECTORY_0_SPRITE;
            case 1 -> ModTextures.CANNON_TRAJECTORY_1_SPRITE;
            default -> ModTextures.CANNON_TRAJECTORY_2_SPRITE;
        };
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, tr, iconLeft, iconTop, iconW, iconW);

        iconLeft = screenWidth / 2 - (96 + 14);
        Identifier tr2 = CannonController.showsTrajectory ? ModTextures.CANNON_TRAJECTORY_SHOWN_SPRITE : ModTextures.CANNON_TRAJECTORY_HIDDEN_SPRITE;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, tr2, iconLeft, iconTop, iconW, iconW);
    }

    private static void renderBarrelOverlay(GuiGraphicsExtractor graphics) {
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        int size = Math.min(w, h);
        int left = (w - size) / 2;
        int top = (h - size) / 2;
        int right = left + size;
        int bottom = top + size;
        int barrelBorderColor = 0xff000000;

        graphics.blit(RenderPipelines.GUI_TEXTURED, ModTextures.CANNON_OVERLAY_TEXTURE, left, top, 0, 0, size, size, size, size);
        graphics.fill(0, 0, w, top, barrelBorderColor);
        graphics.fill(0, bottom, w, h, barrelBorderColor);
        graphics.fill(0, top, left, bottom, barrelBorderColor);
        graphics.fill(right, top, w, bottom, barrelBorderColor);
    }

    //replaces the vanilla one from GuiMixin so it renders in the same layer with the same state
    public static void renderCrossHair(GuiGraphicsExtractor graphics) {
        int w = 9;
        Identifier hitType;
        if (CannonController.getShootingMode() == ShootingMode.STRAIGHT) {
            hitType = ModTextures.CANNON_CROSSHAIR_AIM_SPRITE;
        } else if (CannonController.trajectory == null || CannonController.trajectory.miss()) {
            hitType = ModTextures.CANNON_CROSSHAIR_MISS_SPRITE;
        } else hitType = ModTextures.CANNON_CROSSHAIR_HIT_SPRITE;

        graphics.nextStratum();
        graphics.blitSprite(RenderPipelines.CROSSHAIR, hitType, (graphics.guiWidth() - w) / 2, (graphics.guiHeight() - w) / 2, w, w);
    }

    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (mc.options.hideGui) return;

        if (mc.options.getCameraType().isFirstPerson() &&
                CannonBlockTile.riddenBy(mc.player) != null) {
            renderBarrelOverlay(graphics);
        }

        if (CannonController.isActive()) {

            CannonBlockTile cannon = CannonController.cannon;

            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();

            renderHotBar(graphics, screenWidth, screenHeight, cannon);

            renderBar(graphics, screenWidth, screenHeight, cannon, deltaTracker.getGameTimeDeltaPartialTick(false));

            if (!CannonController.isFirstPersonAiming()) renderTrajectoryIcons(graphics, screenWidth, screenHeight);

        } else if (mc.player.getVehicle() instanceof ITileEntityCarry tc && tc.getCarriedTileEntity() instanceof CannonBlockTile cbt) {
            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();
            renderBar(graphics, screenWidth, screenHeight, cbt, deltaTracker.getGameTimeDeltaPartialTick(false));
        }
    }

    private void renderHotBar(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, CannonBlockTile cannon) {
        int left = screenWidth / 2 - 91;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.CANNON_HOTBAR_SPRITE, left, screenHeight - 22, 182, 22);

        Player player = Minecraft.getInstance().player;
        int yPos = screenHeight - 16 - 3;
        if (cannon.getRider() instanceof AbstractClientPlayer rider) {
            renderFace(graphics, left + 1 + 47 + 2, yPos, rider);
        } else {
            this.renderSlot(graphics, left + 1 + 47 + 2, yPos, player, cannon.getProjectile(), 1);
        }
        this.renderSlot(graphics, left + 1 + 113 + 2, yPos, player, cannon.getFuel(), 1);
    }

    private static void renderFace(GuiGraphicsExtractor graphics, int x, int y, AbstractClientPlayer rider) {
        PlayerFaceExtractor.extractRenderState(graphics, rider.getSkin(), x, y, 16);
    }

    private void renderBar(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, CannonBlockTile cannon,
                           float partialTicks) {
        int xpBarLeft = screenWidth / 2 - 91;

        float c = 1 - cannon.getCooldownAnimation(partialTicks);
        int k = (int) (c * 183.0F);
        int xpBarTop = screenHeight - 32 + 3;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.CANNON_CHARGE_BACKGROUND_SPRITE, xpBarLeft, xpBarTop, 182, 5);
        float f = cannon.getFiringAnimation(partialTicks);

        float min = 0.7F;
        int tint;

        if (f > 0) {
            f = 1 - f;
            float red = Math.min(f * 0.4F + min, 1);

            float green = Math.min(min - f * 0.4f * min, 1);
            float blue = min;

            tint = ARGB.colorFromFloat(1.0F, red, green, min - f * blue);
        } else {
            tint = ARGB.colorFromFloat(1.0F, min, min, min);
        }

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.CANNON_CHARGE_PROGRESS_SPRITE, 183, 5,
                0, 0, xpBarLeft, xpBarTop, k, 5, tint);


        byte power = cannon.getPowerLevel();

        int color = switch (power) {
            case 2 -> 0xffffaa00;
            case 3 -> 0xffff8800;
            case 4 -> 0xffff6600;
            default -> 0xffffcc00;
        };

        String s = String.valueOf(power);
        int i1 = (screenWidth - mc.font.width(s)) / 2;
        int j1 = screenHeight - 31 - 4;
        graphics.text(mc.font, s, i1 + 1, j1, 0xff000000, false);
        graphics.text(mc.font, s, i1 - 1, j1, 0xff000000, false);
        graphics.text(mc.font, s, i1, j1 + 1, 0xff000000, false);
        graphics.text(mc.font, s, i1, j1 - 1, 0xff000000, false);
        graphics.text(mc.font, s, i1, j1, color, false);
    }

    private void renderSlot(GuiGraphicsExtractor guiGraphics, int x, int y, Player player, ItemStack itemStack, int seed) {
        if (!itemStack.isEmpty()) {
            guiGraphics.item(player, itemStack, x, y, seed);
            guiGraphics.itemDecorations(this.mc.font, itemStack, x, y);
        }
    }


}