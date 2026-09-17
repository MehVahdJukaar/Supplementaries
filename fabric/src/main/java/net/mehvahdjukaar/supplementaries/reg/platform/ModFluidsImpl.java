package net.mehvahdjukaar.supplementaries.reg.platform;

import net.mehvahdjukaar.supplementaries.common.items.platform.LumiseneBucketItem;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import static net.mehvahdjukaar.supplementaries.reg.ModFluids.LUMISENE_MAX_LAYERS;

public class ModFluidsImpl {

    public static BucketItem createLumiseneBucket(Item.Properties properties) {
        return new LumiseneBucketItem(ModFluids.LUMISENE_FLUID.get(), properties, LUMISENE_MAX_LAYERS);
    }

}
