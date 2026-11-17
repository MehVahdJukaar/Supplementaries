package net.mehvahdjukaar.supplementaries.client.hud;

import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;

public class SlimedOverlayHud {
    public static final SlimedOverlayHud INSTANCE = new SlimedOverlayHud();
    protected final Minecraft mc;

    protected SlimedOverlayHud() {
        this.mc = Minecraft.getInstance();
    }

    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        float alpha = SlimedData.getAlpha(mc.player, partialTicks);
        if (alpha > 0) {
            int screenHeight = graphics.guiHeight();
            int screenWidth = graphics.guiWidth();
            int slide = (int) (screenHeight / 3f * (1 - alpha));
            graphics.blit(RenderPipelines.GUI_TEXTURED, ModTextures.SLIME_GUI_OVERLAY, 0, 0, 0.0F, 0.0F,
                    screenWidth, screenHeight + slide, screenWidth, screenHeight + slide, ARGB.white(alpha));
        }
    }
}
