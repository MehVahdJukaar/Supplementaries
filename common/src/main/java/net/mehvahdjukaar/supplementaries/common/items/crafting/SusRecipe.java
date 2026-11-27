package net.mehvahdjukaar.supplementaries.common.items.crafting;

import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtOps;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModRecipes;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

public class SusRecipe extends CustomRecipe {

    public static final MapCodec<SusRecipe> CODEC = RecordCodecBuilder.mapCodec((i) -> i.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter((arg) -> arg.ingredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter((arg) -> arg.result)
    ).apply(i, SusRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SusRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, i -> i.ingredient,
            ItemStackTemplate.STREAM_CODEC, i -> i.result,
            SusRecipe::new
    );
    public final Ingredient ingredient;
    public final ItemStackTemplate result;


    public SusRecipe(Ingredient ingredient, ItemStackTemplate result) {
        this.ingredient = ingredient;
        this.result = result;
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        ItemStack gravel = null;
        ItemStack something = null;

        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (gravel == null && ingredient.test(stack)) {
                gravel = stack;
            } else if (!stack.isEmpty()) {
                if (something != null) {
                    return false;
                }
                if (stack.is(ModTags.SUSPICIOUS) || !MiscUtils.isAllowedInShulker(stack, level) ||
                        (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof BrushableBlock)) {
                    return false;
                }
                something = stack;
            }
        }
        return gravel != null && something != null;
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        ItemStack gravel = null;
        ItemStack something = null;

        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (gravel == null && ingredient.test(stack)) {
                gravel = stack;
            } else if (!stack.isEmpty()) {
                something = stack;
            }
        }
        ItemStack result = this.result.apply(1, gravel.getComponentsPatch());

        if (BlockEntityType.BRUSHABLE_BLOCK.isValid(((BlockItem) result.getItem()).getBlock().defaultBlockState())) {
            CompoundTag nbt = new CompoundTag();
            RegistryOps<Tag> ops = Utils.hackyGetRegistryAccess().createSerializationContext(NbtOps.INSTANCE);
            nbt.put("item", ItemStack.CODEC.encodeStart(ops, something.copyWithCount(1)).getOrThrow());

            result.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(BlockEntityType.BRUSHABLE_BLOCK, nbt));
        } else {
            result.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(something.copyWithCount(1))));
        }
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput recipeInput) {
        return NonNullList.withSize(recipeInput.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.SUS_CRAFTING.get();
    }

}
