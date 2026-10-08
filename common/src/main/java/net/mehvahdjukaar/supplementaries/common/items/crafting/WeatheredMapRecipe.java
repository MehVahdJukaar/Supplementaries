package net.mehvahdjukaar.supplementaries.common.items.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.supplementaries.common.items.AntiqueInkItem;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.WeatheredHandler;
import net.mehvahdjukaar.supplementaries.reg.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.lang.ref.WeakReference;

public class WeatheredMapRecipe extends CustomRecipe {

    public static final MapCodec<WeatheredMapRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter((recipe) -> recipe.ink),
            Codec.BOOL.optionalFieldOf("set_antique", false).forGetter((recipe) -> recipe.setAntique)
    ).apply(instance, WeatheredMapRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WeatheredMapRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.ink,
            ByteBufCodecs.BOOL, recipe -> recipe.setAntique,
            WeatheredMapRecipe::new);

    private static WeakReference<ServerLevel> lastLevelHack = null;
    private final Ingredient ink;
    private final boolean setAntique;

    public WeatheredMapRecipe(Ingredient ink, boolean setAntique) {
        this.ink = ink;
        this.setAntique = setAntique;
    }

    public static void onWorldUnload() {
        lastLevelHack = null;
    }

    private static boolean isMap(ItemStack stack) {
        return stack.getItem() == Items.FILLED_MAP;
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {

        ItemStack itemstack = null;
        ItemStack itemstack1 = null;

        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
            } else if (isMap(stack)) {
                if (itemstack != null) {
                    return false;
                }
                itemstack = stack;
            } else if (ink.test(stack)) {
                if (itemstack1 != null) {
                    return false;
                }
                itemstack1 = stack;

            } else return false;
        }
        boolean match = itemstack != null && itemstack1 != null;
        if (match && level instanceof ServerLevel serverLevel) {
            lastLevelHack = new WeakReference<>(serverLevel);
        }
        return match;
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof MapItem) {
                ItemStack s = stack.copy();
                s.setCount(1);
                if (lastLevelHack != null) {
                    WeatheredHandler.setAntique(lastLevelHack.get(), s, setAntique, false);
                    AntiqueInkItem.setAntiqueInk(s, true);
                }
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.ANTIQUE_MAP.get();
    }

}
