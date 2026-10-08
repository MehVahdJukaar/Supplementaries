package net.mehvahdjukaar.supplementaries.common.items.crafting;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class RecipeSpecialDisplayOutput<T extends Recipe<?>> {

    private final Consumer<List<RecipeHolder<T>>> consumer;

    private RecipeSpecialDisplayOutput(Consumer<List<RecipeHolder<T>>> consumer) {
        this.consumer = consumer;
    }

    public static <A extends Recipe<?>> RecipeSpecialDisplayOutput<A> of(Consumer<List<RecipeHolder<A>>> consumer) {
        return new RecipeSpecialDisplayOutput<>(consumer);
    }


    //TODO: skip when real recipe is missing. cant check that on client
    public boolean add(String originalJson, Supplier<List<RecipeHolder<? extends T>>> recipes) {
        consumer.accept((List) recipes.get());
        return true;
    }

}
