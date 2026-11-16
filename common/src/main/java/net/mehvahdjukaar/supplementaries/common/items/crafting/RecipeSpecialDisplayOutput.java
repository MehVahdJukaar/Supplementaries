package net.mehvahdjukaar.supplementaries.common.items.crafting;

import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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

    public boolean add(String originalJson, Supplier<List<RecipeHolder<? extends T>>> recipes) {
        Identifier id = originalJson.contains(":") ? Identifier.parse(originalJson) : Supplementaries.res(originalJson);
        //other mods might not sync theirs
        if (id.getNamespace().equals(Supplementaries.MOD_ID) && (ClientHelper.getSyncedRecipe(ResourceKey.create(Registries.RECIPE, id)) == null)) return false;
        consumer.accept((List) recipes.get());
        return true;
    }

    public void add(Supplier<List<RecipeHolder<? extends T>>> recipes) {
        consumer.accept((List) recipes.get());
    }

}
