package net.mehvahdjukaar.supplementaries.reg;

import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.crafting.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;
import java.util.function.Supplier;

public class ModRecipes {


    //recipes
    public static final Supplier<RecipeSerializer<SusRecipe>> SUS_CRAFTING = reg(
            "sus_crafting", SusRecipe.CODEC, SusRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<BlackboardDuplicateRecipe>> BLACKBOARD_DUPLICATE = reg(
            "blackboard_duplicate", BlackboardDuplicateRecipe::new);
    public static final Supplier<RecipeSerializer<TippedBambooSpikesRecipe>> BAMBOO_SPIKES_TIPPED = reg(
            "bamboo_spikes_tipped", TippedBambooSpikesRecipe::new);
    public static final Supplier<RecipeSerializer<AddChargeRecipe>> ROPE_ARROW_ADD = reg(
            "add_charges", AddChargeRecipe.CODEC, AddChargeRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<FlagFromBannerRecipe>> FLAG_FROM_BANNER = reg(
            "flag_from_banner", FlagFromBannerRecipe::new);
    public static final Supplier<RecipeSerializer<WeatheredMapRecipe>> ANTIQUE_MAP = reg(
            "weathered_map", WeatheredMapRecipe.CODEC, WeatheredMapRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<TatteredBookRecipe>> ANTIQUE_BOOK = reg(
            "antique_book", TatteredBookRecipe.CODEC, TatteredBookRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<SoapClearRecipe>> SOAP_CLEARING = reg(
            "soap_clearing", SoapClearRecipe.CODEC, SoapClearRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<PresentDyeRecipe>> PRESENT_DYE = reg(
            "present_dye", PresentDyeRecipe::new);
    public static final Supplier<RecipeSerializer<ConfettiDyeRecipe>> CONFETTI_DYE = reg(
            "confetti_dye", ConfettiDyeRecipe.CODEC, ConfettiDyeRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<TrappedPresentRecipe>> TRAPPED_PRESENT = reg(
            "trapped_present", TrappedPresentRecipe.CODEC, TrappedPresentRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<ItemLoreRecipe>> ITEM_LORE = reg(
            "item_lore", ItemLoreRecipe.CODEC, ItemLoreRecipe.STREAM_CODEC);
    public static final Supplier<RecipeSerializer<SafeRecipe>> SAFE = reg(
            "safe", SafeRecipe.CODEC, SafeRecipe.STREAM_CODEC);

    public static void init() {
        RegHelper.addClientSyncedRecipes(ModRecipes::addClientSyncedRecipes); //jei and co need them
    }

    private static void addClientSyncedRecipes(RegHelper.ClientSyncedRecipesEvent event) {
        for (var serializer : List.of(SUS_CRAFTING, BLACKBOARD_DUPLICATE, BAMBOO_SPIKES_TIPPED, ROPE_ARROW_ADD,
                FLAG_FROM_BANNER, ANTIQUE_MAP, ANTIQUE_BOOK, SOAP_CLEARING, PRESENT_DYE, CONFETTI_DYE,
                TRAPPED_PRESENT, ITEM_LORE, SAFE)) {
            event.add(serializer.get(), RecipeType.CRAFTING);
        }
    }

    // singletons
    private static <T extends CraftingRecipe> Supplier<RecipeSerializer<T>> reg(String name, Supplier<T> singleton) {
        return RegHelper.registerSpecialRecipe(Supplementaries.res(name), singleton);
    }

    private static <T extends CraftingRecipe> Supplier<RecipeSerializer<T>> reg(
            String name, MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        return RegHelper.registerRecipeSerializer(Supplementaries.res(name), () -> new RecipeSerializer<>(codec, streamCodec));
    }
}
