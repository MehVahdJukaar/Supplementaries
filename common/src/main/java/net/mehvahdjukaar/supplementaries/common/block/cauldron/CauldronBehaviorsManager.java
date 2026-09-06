package net.mehvahdjukaar.supplementaries.common.block.cauldron;

import net.mehvahdjukaar.moonlight.api.map.MapHelper;
import net.mehvahdjukaar.supplementaries.integration.CompatObjects;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LayeredCauldronBlock;

public class CauldronBehaviorsManager {

    private static final CauldronInteraction MAP_INTERACTION = (state, level, pos, player, hand, stack) -> {
        if (MapHelper.removeAllCustomMarkers(level, stack, player)) {

            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    };

    public static void registerBehaviors() {
        for (var item : ModRegistry.FLAGS.values()) {
            CauldronInteraction.WATER.map().put(item.get().asItem(), CauldronInteraction.BANNER);
        }
        for (var item : ModRegistry.BUNTING_ITEMS.values()) {
            CauldronInteraction.WATER.map().put(item.get(), CauldronInteraction.DYED_ITEM);
        }
        CauldronInteraction.WATER.map().put(ModRegistry.QUIVER_ITEM.get(), CauldronInteraction.DYED_ITEM);

        var a = CompatObjects.ATLAS.get();
        if (a != null) {
            CauldronInteraction.WATER.map().put(a, MAP_INTERACTION);
        }
        CauldronInteraction.WATER.map().put(Items.FILLED_MAP, MAP_INTERACTION);
    }
}
