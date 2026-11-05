package net.mehvahdjukaar.supplementaries.common.items.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.supplementaries.common.utils.SoapWashableHelper;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class SoapClearRecipe extends CustomRecipe {

    public static final MapCodec<SoapClearRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter((recipe) -> recipe.soap),
            Codec.INT.optionalFieldOf("dyed_items_amount", 1).forGetter((recipe) -> recipe.dyeAmount)
    ).apply(instance, SoapClearRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SoapClearRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.soap,
            ByteBufCodecs.VAR_INT, recipe -> recipe.dyeAmount,
            SoapClearRecipe::new);

    public final Ingredient soap;
    private final int dyeAmount;

    public SoapClearRecipe(Ingredient soap, int amount) {
        this.soap = soap;
        this.dyeAmount = amount;
    }

    @Override
    public boolean matches(CraftingInput craftingContainer, Level level) {
        int dyes = 0;
        int soaps = 0;

        for (int k = 0; k < craftingContainer.size(); ++k) {
            ItemStack itemstack = craftingContainer.getItem(k);
            if (!itemstack.isEmpty()) {
                Item item = itemstack.getItem();
                boolean isColored = (BlocksColorAPI.getColor(item) != null &&
                        SoapWashableHelper.canCleanColor(item));
                if (isColored || itemstack.has(DataComponents.DYED_COLOR) || hasTrim(itemstack)) {
                    ++dyes;
                } else {
                    if (!soap.test(itemstack)) {
                        return false;
                    }
                    ++soaps;
                }
            }
        }

        return soaps == 1 && dyes == dyeAmount;
    }

    //TODO: JEI view of it
    private boolean hasTrim(ItemStack stack) {
        return stack.has(DataComponents.TRIM);
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        ItemStack toRecolor = ItemStack.EMPTY;
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) {
                Item item = stack.getItem();
                if (BlocksColorAPI.getColor(item) != null ||
                        stack.has(DataComponents.DYED_COLOR) || hasTrim(stack)) {
                    toRecolor = stack.copyWithCount(1);
                }
            }
        }
        toRecolor.remove(DataComponents.TRIM);

        ItemStack result;
        Item i = toRecolor.getItem();
        if (toRecolor.has(ModComponents.CONFETTI_COLORS.get())) {
            result = toRecolor.copy();
            result.remove(ModComponents.CONFETTI_COLORS.get());
            return result;
        } else if (toRecolor.has(DataComponents.DYED_COLOR)) {
            result = toRecolor.copy();
            ItemStack def = toRecolor.getItem().getDefaultInstance();
            if (def.has(DataComponents.DYED_COLOR)) {
                result.set(DataComponents.DYED_COLOR, def.get(DataComponents.DYED_COLOR));
            } else {
                result.remove(DataComponents.DYED_COLOR);
            }
            return result;
        } else {
            Item recolored = BlocksColorAPI.changeColor(i, null);
            if (recolored != null) {
                result = toRecolor.transmuteCopy(recolored, 1);
            } else {
                result = toRecolor.copy();
            }
        }

        result.setCount(1);
        return result;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.SOAP_CLEARING.get();
    }


}

