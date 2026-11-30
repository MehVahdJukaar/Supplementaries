package net.mehvahdjukaar.supplementaries.client.tooltip;

import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//copy of ClientBundleTooltip
public class SelectableContainerTooltip implements ClientTooltipComponent {
    private static final Identifier PROGRESSBAR_BORDER_SPRITE = Identifier.withDefaultNamespace("container/bundle/bundle_progressbar_border");
    private static final Identifier PROGRESSBAR_FILL_SPRITE = Identifier.withDefaultNamespace("container/bundle/bundle_progressbar_fill");
    private static final Identifier PROGRESSBAR_FULL_SPRITE = Identifier.withDefaultNamespace("container/bundle/bundle_progressbar_full");
    private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_highlight_back");
    private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_highlight_front");
    private static final Identifier SLOT_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_background");
    private static final int SLOT_MARGIN = 4;
    private static final int SLOT_SIZE = 24;
    private static final int GRID_WIDTH = 96;
    private static final int PROGRESSBAR_HEIGHT = 13;
    private static final int PROGRESSBAR_WIDTH = 96;
    private static final int PROGRESSBAR_BORDER = 1;
    private static final int PROGRESSBAR_FILL_MAX = 94;
    private static final int PROGRESSBAR_MARGIN_Y = 4;
    private static final Component BUNDLE_FULL_TEXT = Component.translatable("item.minecraft.bundle.full");
    private static final Component BUNDLE_EMPTY_TEXT = Component.translatable("item.minecraft.bundle.empty");
    private final SelectableContainerContent<?> contents;

    public SelectableContainerTooltip(SelectableContainerContent<?> contents) {
        this.contents = contents;
    }

    @Override
    public int getHeight(Font font) {
        return this.backgroundHeight();
    }

    @Override
    public int getWidth(Font font) {
        return GRID_WIDTH;
    }

    @Override
    public boolean showTooltipWithItemInHand() {
        return true;
    }

    private int backgroundHeight() {
        return this.itemGridHeight() + PROGRESSBAR_HEIGHT + PROGRESSBAR_MARGIN_Y * 2;
    }

    private int itemGridHeight() {
        return this.gridSizeY() * SLOT_SIZE;
    }

    private static int getContentXOffset(int tooltipWidth) {
        return (tooltipWidth - GRID_WIDTH) / 2;
    }

    private int gridSizeX() {
        return Mth.positiveCeilDiv(this.slotCount(), this.gridSizeY());
    }

    private int gridSizeY() {
        return Mth.positiveCeilDiv(this.slotCount(), 4);
    }

    private int slotCount() {
        return contents.getSize();
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        List<ItemStack> shownItems = this.contents.getContentUnsafe();
        //slots are fixed here so empty ones show too left to right
        int xStartPos = x + getContentXOffset(w) + (GRID_WIDTH - this.gridSizeX() * SLOT_SIZE) / 2;
        int slotNumber = 0;
        for (int rowNumber = 0; rowNumber < this.gridSizeY(); rowNumber++) {
            for (int columnNumber = 0; columnNumber < this.gridSizeX(); columnNumber++) {
                int drawX = xStartPos + columnNumber * SLOT_SIZE;
                int drawY = y + rowNumber * SLOT_SIZE;
                if (shouldRenderItemSlot(shownItems, slotNumber)) {
                    this.extractSlot(slotNumber, drawX, drawY, shownItems, font, graphics);
                    slotNumber++;
                }
            }
        }

        extractProgressbar(x + getContentXOffset(w), y + this.itemGridHeight() + PROGRESSBAR_MARGIN_Y, font, graphics, this.getWeight());
    }

    private static boolean shouldRenderItemSlot(List<ItemStack> shownItems, int slotNumber) {
        return shownItems.size() > slotNumber;
    }


    private float getWeight() {
        float weight = 0;
        for (ItemStack s : this.contents.getContentUnsafe()) {
            weight += s.getCount() / (float) s.getMaxStackSize();
        }

        return weight / this.slotCount();
    }

    private void extractSlot(int slotNumber, int drawX, int drawY, List<ItemStack> shownItems, Font font, GuiGraphicsExtractor graphics) {
        ItemStack item = shownItems.get(slotNumber);
        boolean hasHighlight = slotNumber == this.contents.getSelectedSlot() && !item.isEmpty();
        if (hasHighlight) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, drawX, drawY, SLOT_SIZE, SLOT_SIZE);
        } else {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_BACKGROUND_SPRITE, drawX, drawY, SLOT_SIZE, SLOT_SIZE);
        }

        graphics.item(item, drawX + SLOT_MARGIN, drawY + SLOT_MARGIN, slotNumber);
        graphics.itemDecorations(font, item, drawX + SLOT_MARGIN, drawY + SLOT_MARGIN);
        if (hasHighlight) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, drawX, drawY, SLOT_SIZE, SLOT_SIZE);
        }
    }

    private static void extractProgressbar(int x, int y, Font font, GuiGraphicsExtractor graphics, float weight) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, getProgressBarTexture(weight), x + PROGRESSBAR_BORDER, y, getProgressBarFill(weight), PROGRESSBAR_HEIGHT);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PROGRESSBAR_BORDER_SPRITE, x, y, PROGRESSBAR_WIDTH, PROGRESSBAR_HEIGHT);
        Component progressBarFillText = getProgressBarFillText(weight);
        if (progressBarFillText != null) {
            graphics.centeredText(font, progressBarFillText, x + PROGRESSBAR_WIDTH / 2, y + 3, -1);
        }
    }

    private static int getProgressBarFill(float weight) {
        return Mth.clamp((int) (weight * PROGRESSBAR_FILL_MAX), 0, PROGRESSBAR_FILL_MAX);
    }


    private static Identifier getProgressBarTexture(float weight) {
        return (weight >= 1) ? PROGRESSBAR_FULL_SPRITE : PROGRESSBAR_FILL_SPRITE;
    }

    @Nullable
    private static Component getProgressBarFillText(float weight) {
        if (weight == 0) {
            return BUNDLE_EMPTY_TEXT;
        } else {
            return weight >= 1 ? BUNDLE_FULL_TEXT : null;
        }
    }
}
