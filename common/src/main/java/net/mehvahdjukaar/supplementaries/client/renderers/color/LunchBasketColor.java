package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.supplementaries.common.block.tiles.LunchBoxBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public class LunchBasketColor implements BlockTintSource {

    @Override
    public int color(BlockState state) {
        return ARGB.opaque(0);
    }

    @Override
    public int colorInWorld(BlockState blockState, BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        LunchBoxBlockTile be = ModRegistry.LUNCH_BASKET_TILE.get().getBlockEntity(blockAndTintGetter, blockPos);
        if (be != null) {
            DyedItemColor dc = be.getDyedColor();
            if (dc != null) {
                return ARGB.opaque(dc.rgb());
            }
        }
        return ARGB.opaque(0);
    }
}
