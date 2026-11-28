package net.mehvahdjukaar.supplementaries.common.items.tooltip_components;

import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record PaintingTooltip(PaintingVariant data) implements TooltipComponent {
}
