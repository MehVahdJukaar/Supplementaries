package net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip;

import com.misterpemodder.shulkerboxtooltip.api.PreviewContext;
import com.misterpemodder.shulkerboxtooltip.api.PreviewType;
import com.misterpemodder.shulkerboxtooltip.api.provider.PreviewProvider;
import com.misterpemodder.shulkerboxtooltip.api.renderer.PreviewRenderer;
import com.misterpemodder.shulkerboxtooltip.api.renderer.RenderContext;
import com.misterpemodder.shulkerboxtooltip.impl.hook.GuiGraphicsExtensions;
import net.mehvahdjukaar.supplementaries.common.inventories.VariableSizeContainerMenu;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public class VariableSizePreviewRenderer implements PreviewRenderer {

    private static final PreviewRenderer DELEGATE = PreviewRenderer.getModRendererInstance();

    private final Supplier<Integer> unlockedSlots;
    private final Identifier texture;
    private List<ItemStack> items;
    private PreviewType previewType;
    private int[] dims;

    public VariableSizePreviewRenderer(Supplier<Integer> unlockedSlots, Identifier texture) {
        this.unlockedSlots = unlockedSlots;
        this.items = List.of();
        this.initDims();
        this.texture = texture;
    }

    @Override
    public int getHeight() {
        if (this.previewType != PreviewType.FULL) {
            return DELEGATE.getHeight();
        }
        return 7 + this.dims[1] * 18 + 7;
    }

    @Override
    public int getWidth() {
        if (this.previewType != PreviewType.FULL) {
            return DELEGATE.getHeight();
        }
        return 7 + this.dims[0] * 18 + 7;
    }

    @Override
    public void setPreview(PreviewContext context, PreviewProvider provider) {
        this.items = provider.getInventory(context);
        this.initDims();
        DELEGATE.setPreview(context, provider);
    }

    private void initDims() {
        int size = this.unlockedSlots.get();
        this.dims = VariableSizeContainerMenu.getRatio(size);
        if (this.dims[0] > 9) {
            this.dims[0] = 9;
            this.dims[1] = (int) Math.ceil(size / 9f);
        }
    }

    @Override
    public void setPreviewType(PreviewType type) {
        this.previewType = type;
        DELEGATE.setPreviewType(type);
    }

    @Override
    public void draw(RenderContext context) {
        if (this.previewType != PreviewType.FULL) {
            DELEGATE.draw(context);
            return;
        }
        int x = context.x();
        int y = context.y();
        GuiGraphicsExtractor graphics = context.graphics();
        Font font = context.font();
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        this.renderBackground(x, y, graphics);
        this.renderSlots(x, y, graphics, font, mouseX, mouseY);
        this.renderInnerTooltip(x, y, graphics, font, mouseX, mouseY);
    }

    private void renderBackground(int x, int y, GuiGraphicsExtractor graphics) {
        int w = this.dims[0] * 18;
        int h = this.dims[1] * 18;
        int rEdgeOffset = 7 + w;
        int bEdgeOffset = 7 + h;

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, rEdgeOffset, 7, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + rEdgeOffset, y, 7 + 9 * 18, 0, 7, 7, 256, 256);

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + 7, 0, 7, rEdgeOffset, h, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + rEdgeOffset, y + 7, 7 + 9 * 18, 7, 7, h, 256, 256);

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + bEdgeOffset, 0, 159, rEdgeOffset, 7, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + rEdgeOffset, y + bEdgeOffset, 7 + 9 * 18, 159,
                7, 7, 256, 256);
    }

    private void renderSlots(int x, int y, GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        int dimx;
        int slot = 0;
        int size = this.unlockedSlots.get();
        for (int h = 0; h < this.dims[1]; ++h) {
            dimx = Math.min(this.dims[0], size);
            int xp = 7 + (this.dims[0] * 18) / 2 - (dimx * 18) / 2;
            for (int j = 0; j < dimx; ++j) {
                int slotX = xp + x + j * 18;
                int slotY = 7 + y + 18 * h;
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.SLOT_SPRITE, slotX, slotY, 18, 18);

                boolean hovered = mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18;
                if (hovered) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.SLOT_HIGHLIGHT_BACK_SPRITE, slotX - 3, slotY - 3, 24, 24);
                }

                if (slot < this.items.size()) {
                    ItemStack stack = this.items.get(slot);
                    graphics.fakeItem(stack, slotX + 1, slotY + 1);
                    graphics.itemDecorations(font, stack, slotX + 1, slotY + 1);
                }
                if (hovered) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.SLOT_HIGHLIGHT_FRONT_SPRITE, slotX - 3, slotY - 3, 24, 24);
                }
                ++slot;

            }
            size -= dims[0];
        }
    }

    private ItemStack getStackAt(int x, int y) {
        int slot = -1;

        if (y >= 7) {
            int slotY = (y - 7) / 18;
            int size = this.unlockedSlots.get() - this.dims[0] * slotY;
            int dimx = Math.min(this.dims[0], size);
            int xp = 7 + (this.dims[0] * 18) / 2 - (dimx * 18) / 2;

            if (x >= xp) {
                int slotX = (x - xp) / 18;
                if (slotX < dimx) {
                    slot = slotX + slotY * this.dims[0];
                }
            }
        }

        if (slot >= 0 && slot < this.items.size()) {
            return this.items.get(slot);
        }
        return ItemStack.EMPTY;
    }

    private void renderInnerTooltip(
            int x, int y, GuiGraphicsExtractor graphics, Font font, int mouseX,
            int mouseY
    ) {
        ItemStack stack = this.getStackAt(mouseX - x, mouseY - y);

        if (!stack.isEmpty()) {
            GuiGraphicsExtensions.renderTooltipImmediate(graphics,
                    () -> graphics.setTooltipForNextFrame(font, stack, mouseX, mouseY));
        }
    }

}
