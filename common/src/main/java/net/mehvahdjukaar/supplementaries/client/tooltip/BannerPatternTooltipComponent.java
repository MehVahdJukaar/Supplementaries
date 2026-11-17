package net.mehvahdjukaar.supplementaries.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.BannerPatternTooltip;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;

public class BannerPatternTooltipComponent implements ClientTooltipComponent {

    private final int size = ClientConfigs.Tweaks.TOOLTIP_IMAGE_SIZE.get();
    private final SpriteId spriteId;

    public BannerPatternTooltipComponent(BannerPatternTooltip tooltip) {
        this.spriteId = Sheets.getBannerSprite(tooltip.pattern());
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
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(spriteId);
        SpriteContents contents = sprite.contents();

        int width = contents.width();
        int height = contents.height();

        RenderUtil.blitSpriteSection(graphics, x, y, size, size,
                1f / width, (1f / height) * 12, (int) (20f / 64 * width), (int) (20f / 64 * height), sprite);

        graphics.pose().popMatrix();
    }
}