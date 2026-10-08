package net.mehvahdjukaar.supplementaries.common.items.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.supplementaries.common.items.components.ConfettiColors;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class ConfettiDyeRecipe extends CustomRecipe {

    public static final MapCodec<ConfettiDyeRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter((recipe) -> recipe.confetti),
            Codec.INT.fieldOf("max_colors").orElse(4).forGetter((recipe) -> recipe.maxColors)
    ).apply(instance, ConfettiDyeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConfettiDyeRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.confetti,
            ByteBufCodecs.INT, recipe -> recipe.maxColors,
            ConfettiDyeRecipe::new);

    private final int maxColors;
    private final Ingredient confetti;

    public ConfettiDyeRecipe(Ingredient confetti, int maxColors) {
        this.confetti = confetti;
        this.maxColors = maxColors;
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        int i = 0;
        int j = 0;

        for (int k = 0; k < inv.size(); ++k) {
            ItemStack itemstack = inv.getItem(k);
            if (!itemstack.isEmpty()) {
                if (confetti.test(itemstack)) {
                    ++i;
                    var existing = itemstack.get(ModComponents.CONFETTI_COLORS.get());
                    if (existing != null && existing.size() >= maxColors) return false;

                } else {
                    if (ConfettiColors.getRgbColor(itemstack) == null) {
                        return false;
                    }

                    ++j;
                }

                if (j > 1 || i > 1) {
                    return false;
                }
            }
        }


        return i == 1 && j == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        ItemStack itemstack = ItemStack.EMPTY;
        int dyecolor = 0;
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) {
                if (confetti.test(stack)) {
                    itemstack = stack;
                } else {
                    Integer rgb = ConfettiColors.getRgbColor(stack);
                    if (rgb != null) {
                        dyecolor = rgb;
                    }
                }
            }
        }
        ItemStack result = itemstack.copyWithCount(1);
        ConfettiColors colorComp = result.getOrDefault(ModComponents.CONFETTI_COLORS.get(), ConfettiColors.EMPTY);
        result.set(ModComponents.CONFETTI_COLORS.get(),
                colorComp.withAddedColor(dyecolor));
        return result;
    }

    @Override
    public String group() {
        return "confetti_dye";
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.CONFETTI_DYE.get();
    }

}

