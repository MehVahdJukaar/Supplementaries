package net.mehvahdjukaar.supplementaries.integration;

import com.misterpemodder.shulkerboxtooltip.api.ShulkerBoxTooltipApi;
import com.misterpemodder.shulkerboxtooltip.api.provider.PreviewProviderRegistry;
import net.mehvahdjukaar.candlelight.api.PlatformImpl;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.SackItem;
import net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip.LunchBasketPreviewProvider;
import net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip.SackPreviewProvider;
import net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip.SafePreviewProvider;
import net.mehvahdjukaar.supplementaries.reg.ModConstants;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ShulkerBoxTooltipCompat implements ShulkerBoxTooltipApi {

    public static boolean hasPreviewProvider(ItemStack stack) {
        return ShulkerBoxTooltipApi.getPreviewProviderForStack(stack) != null;
    }

    @PlatformImpl
    public static void setup() {
        throw new AssertionError();
    }

    @Override
    public void registerProviders(PreviewProviderRegistry registry) {
        registry.register(Supplementaries.res(ModConstants.SAFE_NAME), new SafePreviewProvider(),
                ModRegistry.SAFE_ITEM.get());
        Item[] sacks = BuiltInRegistries.ITEM.stream()
                .filter(SackItem.class::isInstance)
                .toArray(Item[]::new);
        registry.register(Supplementaries.res(ModConstants.SACK_NAME), new SackPreviewProvider(), sacks);
        registry.register(Supplementaries.res(ModConstants.LUNCH_BASKET_NAME), new LunchBasketPreviewProvider(),
                ModRegistry.LUNCH_BASKET_ITEM.get());
    }

}
