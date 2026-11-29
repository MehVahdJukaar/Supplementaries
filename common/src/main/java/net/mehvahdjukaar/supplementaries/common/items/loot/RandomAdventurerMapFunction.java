package net.mehvahdjukaar.supplementaries.common.items.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.supplementaries.common.entities.trades.AdventurerMapsHandler;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class RandomAdventurerMapFunction extends LootItemConditionalFunction {

    public static final MapCodec<RandomAdventurerMapFunction> CODEC = RecordCodecBuilder.mapCodec((instance) ->
            commonFields(instance).apply(instance, RandomAdventurerMapFunction::new));

    public RandomAdventurerMapFunction(List<LootItemCondition> pConditions) {
        super(pConditions);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return ModRegistry.RANDOM_ADVENTURER_MAP_FUNCTION.get();
    }

    //empty stack drops the whole trade
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Vec3 origin = context.getOptionalParameter(LootContextParams.ORIGIN);
        if (origin == null) {
            return ItemStack.EMPTY;
        }
        return AdventurerMapsHandler.createMapOrQuill(context.getLevel(), BlockPos.containing(origin), null,
                CommonConfigs.Tweaks.RANDOM_ADVENTURER_MAX_SEARCH_RADIUS.get(),
                true, 2, null, "filled_map.adventure", 0x78151a,
                CommonConfigs.Tweaks.QUARK_QUILL.get());
    }

}
