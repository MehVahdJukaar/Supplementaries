package net.mehvahdjukaar.supplementaries.client.tooltip;

import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.SherdTooltip;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

public class SherdTooltipComponent implements ClientTooltipComponent {

    private final int size = ClientConfigs.Tweaks.TOOLTIP_IMAGE_SIZE.get();
    private final ResourceKey<DecoratedPotPattern> pattern;

    public SherdTooltipComponent(SherdTooltip tooltip) {
        this.pattern = tooltip.sherd();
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
        SpriteId potSprite = Sheets.getDecoratedPotSprite(pattern);
        if (potSprite != null) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(potSprite);
            //else error
            var contents = sprite.contents();
            int width = contents.width();
            int height = contents.height();
            RenderUtil.blitSpriteSection(graphics, x, y, size, size,
                    2 * (1f / width), 2 * (1f / height), (int) (12 * (16f / width)), (int) (12 * (16f / width)), sprite);
        }
    }
}