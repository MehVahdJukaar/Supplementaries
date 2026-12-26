package net.mehvahdjukaar.supplementaries.integration;

import mcp.mobius.waila.api.*;
import mcp.mobius.waila.api.data.ItemData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.AbstractPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SafeBlockTile;

public class WthitCompat implements IWailaCommonPlugin {

    @Override
    public void register(ICommonRegistrar registrar) {
        //runs before default item providers
        int priority = WailaConstants.DEFAULT_PRIORITY - 500;
        registrar.<SafeBlockTile, SafeBlockTile>blockData((data, accessor, config) -> {
            if (!accessor.getTarget().canOpen(accessor.getPlayer())) {
                data.blockAll(ItemData.TYPE);
            }
        }, SafeBlockTile.class, priority);
        registrar.<AbstractPresentBlockTile, AbstractPresentBlockTile>blockData((data, accessor, config) -> {
            if (!accessor.getTarget().canSeeContents(accessor.getPlayer())) {
                data.blockAll(ItemData.TYPE);
            }
        }, AbstractPresentBlockTile.class, priority);
    }
}
