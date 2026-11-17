package net.mehvahdjukaar.supplementaries.client.tooltip;

import net.mehvahdjukaar.supplementaries.client.BlackboardTextureManager;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class BlackboardTooltipComponent implements ClientTooltipComponent {

    private final int size = ClientConfigs.Tweaks.TOOLTIP_IMAGE_SIZE.get();
    private final Identifier texture;

    public BlackboardTooltipComponent(BlackboardData key) {
        this.texture = BlackboardTextureManager.getInstance(key).getTextureLocation();
    }

    @Override
    public int getHeight(Font font) {
        return size + 2;
    }

    @Override
    public int getWidth(Font pFont) {
        return size;
    }

    @Override
    public void extractImage(Font pFont, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        graphics.pose().pushMatrix();

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, size, size, size, size);

        graphics.pose().popMatrix();
    }
}