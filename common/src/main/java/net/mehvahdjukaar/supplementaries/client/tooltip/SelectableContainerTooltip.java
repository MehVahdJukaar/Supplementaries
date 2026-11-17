package net.mehvahdjukaar.supplementaries.client.tooltip;

import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SelectableContainerTooltip implements ClientTooltipComponent {

    private final SelectableContainerContent<?> contents;

    public SelectableContainerTooltip(SelectableContainerContent<?> content) {
        this.contents = content;
    }

    @Override
    public int getHeight(Font font) {
        return this.gridSizeY() * 20 + 2 + 4;
    }

    @Override
    public int getWidth(Font font) {
        return this.gridSizeX() * 18 + 2;
    }

    private int backgroundWidth() {
        return this.gridSizeX() * 18 + 2;
    }

    private int backgroundHeight() {
        return this.gridSizeY() * 20 + 2;
    }

    @Override
    public void extractImage(Font font, int mouseX, int mouseY, int w, int h, GuiGraphicsExtractor guiGraphics) {
        int i = this.gridSizeX();
        int j = this.gridSizeY();
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.QUIVER_TOOLTIP_BACKGROUND_SPRITE, mouseX, mouseY, this.backgroundWidth(), this.backgroundHeight());
        int k = 0;

        for (int l = 0; l < j; ++l) {
            for (int m = 0; m < i; ++m) {
                int n = mouseX + m * 18 + 1;
                int o = mouseY + l * 20 + 1;
                this.renderSlot(n, o, k++, guiGraphics, font);
            }
        }

    }

    private void renderSlot(int x, int y, int itemIndex, GuiGraphicsExtractor guiGraphics, Font font) {
        List<ItemStack> items = this.contents.getContentUnsafe();
        if (itemIndex >= items.size()) {
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.QUIVER_TOOLTIP_SLOT_SPRITE, x, y, 18, 20);
        } else {
            ItemStack itemStack = items.get(itemIndex);
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.QUIVER_TOOLTIP_SLOT_SPRITE, x, y, 18, 20);
            guiGraphics.item(itemStack, x + 1, y + 1, itemIndex);
            guiGraphics.itemDecorations(font, itemStack, x + 1, y + 1);
            if (itemIndex == contents.getSelectedSlot()) {
                guiGraphics.fill(x + 1, y + 1, x + 17, y + 17, 0x80ffffff);
            }

        }
    }

    private int gridSizeX() {
        return this.contents.getSize();
    }

    private int gridSizeY() {
        return 1;
    }

}

