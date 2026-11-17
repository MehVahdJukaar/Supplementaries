package net.mehvahdjukaar.supplementaries.client.screens.widgets;


import net.mehvahdjukaar.supplementaries.client.screens.BlackBoardScreen;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;


public class DyeBlackBoardButton extends BlackboardButton {

    public static final int SIZE = 10;

    public DyeBlackBoardButton(BlackBoardScreen screen, int x, int y, byte color) {
        super(screen, x, y, color, SIZE, ModTextures.BLACKBOARD_DYE_OUTLINE_SPRITE);
    }

    @Override
    protected void onClick() {
        parent.setSelectedColor(this.color);
    }


    @Override
    protected void renderButton(GuiGraphicsExtractor graphics) {
        int rgb = this.color == 0 ? DyeColor.BLACK.getMapColor().col : BlackboardBlock.colorFromByte(this.color);
        float mul = shouldDrawOverlay ? 1.2f : 1.0f;
        float b = Mth.clamp(ARGB.blue(rgb) / 255f * mul, 0, 1);
        float r = Mth.clamp(ARGB.red(rgb) / 255f * mul, 0, 1);
        float g = Mth.clamp(ARGB.green(rgb) / 255f * mul, 0, 1);

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ModTextures.BLACKBOARD_DYE_SPRITE,
                this.x, this.y, size, size, ARGB.colorFromFloat(1.0F, r, g, b));
        this.shouldDrawOverlay = parent.getSelectedColor() == this.color;
    }

}

