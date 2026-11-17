package net.mehvahdjukaar.supplementaries.client.screens.widgets;


import com.mojang.blaze3d.platform.InputConstants;
import net.mehvahdjukaar.supplementaries.client.screens.BlackBoardScreen;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;


public abstract class BlackboardButton implements GuiEventListener, Renderable, NarratableEntry {
    public final int size;
    public final int x;
    public final int y;
    protected final BlackBoardScreen parent;
    private final Identifier outlineTexture;
    protected boolean shouldDrawOverlay;
    protected byte color;
    protected boolean focused;

    public BlackboardButton(BlackBoardScreen screen, int x, int y, byte color, int size,
                            Identifier outlineTexture) {
        this.x = x;
        this.y = y;
        this.parent = screen;
        this.color = color;
        this.size = size;
        this.outlineTexture = outlineTexture;
    }

    public byte getColor() {
        return color;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        this.shouldDrawOverlay = this.isMouseOver(mouseX, mouseY);

        renderButton(graphics);

        if (this.isShouldDrawOverlay()) {
            renderHoverOverlay(graphics);
        }
    }

    protected abstract void renderButton(GuiGraphicsExtractor graphics);

    public void renderHoverOverlay(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.outlineTexture,
                this.x - 1, this.y - 1, size + 2, size + 2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.isValidClickButton(event.button())) {
            boolean flag = this.isMouseOver(event.x(), event.y());
            if (flag) {
                GuiHelper.playClickSound();
                this.onClick();
                return true;
            }
        }
        return false;
    }

    protected abstract void onClick();

    protected boolean isValidClickButton(int button) {
        return button == InputConstants.MOUSE_BUTTON_LEFT;
    }

    public boolean isShouldDrawOverlay() {
        return this.shouldDrawOverlay;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return GuiHelper.isMouseOver(mouseX, mouseY, this.x, this.y, size, size);
    }

    @Override
    public NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {

    }

}

