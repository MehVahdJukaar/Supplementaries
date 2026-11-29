package net.mehvahdjukaar.supplementaries.common.items.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class WrapInPresentFunction extends LootItemConditionalFunction {

    public static final MapCodec<WrapInPresentFunction> CODEC = RecordCodecBuilder.mapCodec((instance) ->
            commonFields(instance).apply(instance, WrapInPresentFunction::new));

    public WrapInPresentFunction(List<LootItemCondition> pConditions) {
        super(pConditions);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return ModRegistry.WRAP_IN_PRESENT_FUNCTION.get();
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (!MiscUtils.getFestivity().isChristmas() || !CommonConfigs.Functional.PRESENT_ENABLED.get()) {
            return stack;
        }

        RandomSource random = context.getRandom();
        Block randomPresent = ModRegistry.PRESENTS.get(DyeColor.values()[
                random.nextInt(DyeColor.values().length)]).get();
        PresentBlockTile dummyTile = new PresentBlockTile(BlockPos.ZERO,
                randomPresent.defaultBlockState());
        dummyTile.setLevel(context.getLevel());
        dummyTile.setItem(0, stack);
        Entity e = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (e != null) {
            dummyTile.setSender(e.getName().getString());
        }
        dummyTile.setPublic();


        return  Utils.saveTileToItem(dummyTile);
    }

}