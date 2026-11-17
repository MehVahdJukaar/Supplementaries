package net.mehvahdjukaar.supplementaries.client.tooltip;

import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.PaintingTooltip;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;

public class PaintingTooltipComponent implements ClientTooltipComponent {

    private final PaintingVariant pattern;
    private final int height;
    private final int width;

    public PaintingTooltipComponent(PaintingTooltip painting) {

        this.pattern = painting.data();
        float h = pattern.height() * 16;
        float w = pattern.width() * 16;
        int size = ClientConfigs.Tweaks.TOOLTIP_IMAGE_SIZE.get();
        if (h > w) {
            this.height = size;
            this.width = (int) ((size / h) * w);
        } else {
            this.width = size;
            this.height = (int) ((size / w) * h);
        }
    }

    @Override
    public int getHeight(Font font) {
        return height + 2;
    }

    @Override
    public int getWidth(Font pFont) {
        return width;
    }

    @Override
    public void extractImage(Font pFont, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        graphics.pose().pushMatrix();
        var sprite = Minecraft.getInstance().getAtlasManager().get(new SpriteId(Sheets.PAINTINGS_SHEET, pattern.assetId()));

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);

        graphics.pose().popMatrix();
    }
}