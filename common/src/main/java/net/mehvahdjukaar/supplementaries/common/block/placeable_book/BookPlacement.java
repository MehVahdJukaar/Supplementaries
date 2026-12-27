package net.mehvahdjukaar.supplementaries.common.block.placeable_book;

import net.mehvahdjukaar.supplementaries.common.events.overrides.SuppAdditionalPlacement;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BookPlacement extends SuppAdditionalPlacement {

    private final boolean horizontal;

    public BookPlacement(boolean horizontal) {
        super(getPile(horizontal));
        this.horizontal = horizontal;
    }

    private static Block getPile(boolean horizontal) {
        return horizontal ? ModRegistry.BOOK_PILE_H.get() : ModRegistry.BOOK_PILE.get();
    }

    private Block getPileToPlace(BlockPlaceContext context) {
        boolean canChoose = CommonConfigs.Tweaks.MIXED_BOOKS.get() && context.getPlayer() != null;
        if (!canChoose) return getPile(horizontal);
        return getPile(context.getNearestLookingDirection() != Direction.DOWN);
    }

    @Nullable
    @Override
    public BlockState overrideGetPlacementState(BlockPlaceContext context) {
        Block pile = getPileToPlace(context);
        return getBlockPlacer().mimicGetPlacementState(context, pile);
    }

    @Override
    public InteractionResult overrideUseOn(UseOnContext context, FoodProperties foodProperties) {
        Block pile = getPileToPlace(new BlockPlaceContext(context));
        return getBlockPlacer().mimicUseOn(context, pile, foodProperties);
    }

    @Override
    public InteractionResult overridePlace(BlockPlaceContext context) {
        Block pile = getPileToPlace(context);
        return getBlockPlacer().mimicPlace(context, pile, null);
    }
}
