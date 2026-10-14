package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.BannerPatternTooltip;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Item.class)
public abstract class ItemBannerPatternTooltipMixin {
    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void supp$bannerPatternPreview(ItemStack stack, CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        if (!ClientConfigs.Tweaks.BANNER_PATTERN_TOOLTIP.get()) return;
        HolderSet<BannerPattern> patterns = stack.get(DataComponents.PROVIDES_BANNER_PATTERNS);
        if (patterns != null) {
            BannerPatternTooltip tooltip = BannerPatternTooltip.create(patterns);
            if (tooltip != null) cir.setReturnValue(Optional.of(tooltip));
        }
    }
}
