package net.mehvahdjukaar.supplementaries.common.items.tooltip_components;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.level.block.entity.BannerPattern;

public record BannerPatternTooltip(Holder<BannerPattern> pattern) implements TooltipComponent {


    public static BannerPatternTooltip create(HolderSet<BannerPattern> patterns) {
        return patterns.stream().findAny().map(BannerPatternTooltip::new).orElse(null);
    }
}
