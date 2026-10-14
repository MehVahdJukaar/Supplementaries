package net.mehvahdjukaar.supplementaries.common.block.cauldron;

import net.mehvahdjukaar.moonlight.api.map.MapHelper;
import net.mehvahdjukaar.supplementaries.integration.CompatObjects;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LayeredCauldronBlock;

public class CauldronBehaviorsManager {

    private static final CauldronInteraction MAP_INTERACTION = (state, level, pos, player, hand, stack) -> {
        if (MapHelper.removeAllCustomMarkers(level, stack, player)) {

            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    };

    public static void registerBehaviors() {
        for (var item : ModRegistry.FLAGS.values()) {
            CauldronInteractions.WATER.put(item.get().asItem(), CauldronInteractions::bannerInteraction);
        }
        for (var item : ModRegistry.BUNTING_ITEMS.values()) {
            CauldronInteractions.WATER.put(item.get(), CauldronInteractions::dyedItemIteration);
        }
        CauldronInteractions.WATER.put(ModRegistry.QUIVER_ITEM.get(), CauldronInteractions::dyedItemIteration);

        var a = CompatObjects.ATLAS.get();
        if (a != null) {
            CauldronInteractions.WATER.put(a, MAP_INTERACTION);
        }
        CauldronInteractions.WATER.put(Items.FILLED_MAP, MAP_INTERACTION);
    }
}
