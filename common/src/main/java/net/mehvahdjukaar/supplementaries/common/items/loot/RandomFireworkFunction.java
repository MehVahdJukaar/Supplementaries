package net.mehvahdjukaar.supplementaries.common.items.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.ArrayList;
import java.util.List;

public class RandomFireworkFunction extends LootItemConditionalFunction {

    public static final MapCodec<RandomFireworkFunction> CODEC = RecordCodecBuilder.mapCodec((instance) ->
            commonFields(instance).apply(instance, RandomFireworkFunction::new));

    private static final DyeColor[] VIBRANT_COLORS = new DyeColor[]{DyeColor.WHITE, DyeColor.ORANGE, DyeColor.MAGENTA, DyeColor.LIGHT_BLUE,
            DyeColor.YELLOW, DyeColor.LIME, DyeColor.PINK, DyeColor.CYAN, DyeColor.PURPLE, DyeColor.BLUE, DyeColor.GREEN, DyeColor.RED};

    public RandomFireworkFunction(List<LootItemCondition> pConditions) {
        super(pConditions);
    }


    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return ModRegistry.RANDOM_FIREWORK_FUNCTION.get();
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        RandomSource random = context.getRandom();
        if (stack.is(Items.FIREWORK_STAR)) {
            stack.set(DataComponents.FIREWORK_EXPLOSION, createRandomFireworkStar(random, List.of()));
        } else if (stack.is(Items.FIREWORK_ROCKET)) {
            List<FireworkExplosion> explosions = new ArrayList<>();

            int stars = 0;
            List<FireworkExplosion.Shape> usedShapes = new ArrayList<>();
            do {
                explosions.add(createRandomFireworkStar(random, usedShapes));
                stars++;
            } while (random.nextFloat() < 0.42f && stars < 7);
            int flightDuration = random.nextInt(3) + 1;
            stack.set(DataComponents.FIREWORKS, new Fireworks(flightDuration, explosions));
        }
        return stack;
    }

    private static FireworkExplosion createRandomFireworkStar(RandomSource random, List<FireworkExplosion.Shape> usedShapes) {
        ArrayList<FireworkExplosion.Shape> possible = new ArrayList<>(List.of(FireworkExplosion.Shape.values()));
        possible.removeAll(usedShapes);
        FireworkExplosion.Shape shape;
        boolean twinkle = random.nextFloat() < 0.42f;
        boolean trail = random.nextFloat() < 0.42f;
        if (possible.isEmpty()) {
            shape = FireworkExplosion.Shape.values()[random.nextInt(FireworkExplosion.Shape.values().length)];
        } else {
            shape = possible.get(random.nextInt(possible.size()));
        }
        IntList colors = new IntArrayList();
        int colorCount = 0;

        do {
            colors.add(VIBRANT_COLORS[random.nextInt(VIBRANT_COLORS.length)].getFireworkColor());
            colorCount++;
        } while (random.nextFloat() < 0.42f && colorCount < 9);


        IntList fadeColors = new IntArrayList();
        if (random.nextBoolean()) {
            colorCount = 0;
            do {
                fadeColors.add(VIBRANT_COLORS[random.nextInt(VIBRANT_COLORS.length)].getFireworkColor());
                colorCount++;
            } while (random.nextFloat() < 0.42f && colorCount < 9);
        }
        return new FireworkExplosion(shape, colors, fadeColors, trail, twinkle);
    }

}
