package net.mehvahdjukaar.supplementaries.common.items.crafting;

import net.mehvahdjukaar.moonlight.api.misc.HolderRef;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.AntiqueInkItem;
import net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.common.items.components.ConfettiColors;
import net.mehvahdjukaar.supplementaries.common.utils.SoapWashableHelper;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;

import org.jetbrains.annotations.Nullable;

import java.util.*;

public class SpecialRecipeDisplays {

    private static final Recipe.CommonInfo DISPLAY_INFO = new Recipe.CommonInfo(false);

    @Nullable
    private static Recipe<?> getSynced(String name) {
        var holder = ClientHelper.getSyncedRecipe(ResourceKey.create(Registries.RECIPE, Supplementaries.res(name)));
        if (holder == null) {
            return null;
        }
        return holder.value();
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createAntiqueMapRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.antique_map";
        if (!(getSynced("antique_map") instanceof WeatheredMapRecipe weathered) || !weathered.setAntique){
            return recipes;
        }

        ItemStack stack = new ItemStack(Items.FILLED_MAP);
        stack.set(DataComponents.ITEM_NAME, Component.translatable("filled_map.antique"));
        AntiqueInkItem.setAntiqueInk(stack, true);

        Ingredient map = Ingredient.of(Items.FILLED_MAP);

        List<Ingredient> inputs = List.of(map, weathered.ink);
        Identifier id = Supplementaries.res("antique_map_create_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(stack), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createAntiqueBookRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.antique_book";
        if (!(getSynced("antique_book") instanceof TatteredBookRecipe tattered) || !tattered.setAntique) {
            return recipes;
        }

        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        AntiqueInkItem.setAntiqueInk(stack, true);

        Ingredient book = Ingredient.of(Items.WRITTEN_BOOK);

        List<Ingredient> inputs = List.of(book, tattered.requiredInk);
        Identifier id = Supplementaries.res("/antique_book_create_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(stack), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createRopeArrowCreateRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.rope_arrow";
        if (!(getSynced("rope_arrow_create") instanceof AddChargeRecipe create)) return  recipes;

        ItemStack ropeArrow = new ItemStack(ModRegistry.ROPE_ARROW_ITEM.get());
        ropeArrow.setDamageValue(ropeArrow.getMaxDamage() - 4);

        Ingredient arrow = create.targetItem;
        Ingredient rope = create.targetCharge;
        List<Ingredient> inputs = List.of(arrow, rope, rope, rope, rope);
        Identifier id = Supplementaries.res("/rope_arrow_create_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.EQUIPMENT, group),
                ItemStackTemplate.fromNonEmptyStack(ropeArrow), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createRopeArrowAddRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.rope_arrow_add";
        if (!(getSynced("rope_arrow_add") instanceof AddChargeRecipe add)){
            return recipes;
        }

        ItemStack ropeArrow = new ItemStack(ModRegistry.ROPE_ARROW_ITEM.get());

        Ingredient arrow = add.targetItem;
        Ingredient rope = add.targetCharge;
        List<Ingredient> inputs = List.of(rope, rope, rope, rope, arrow, rope, rope, rope, rope);
        Identifier id = Supplementaries.res("/rope_arrow_add_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.EQUIPMENT, group),
                ItemStackTemplate.fromNonEmptyStack(ropeArrow), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createSoapCleanRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.soap";
        if (!(getSynced("soap/clear") instanceof SoapClearRecipe soapClear)) {
            return recipes;
        }

        for (String k : BlocksColorAPI.getBlockKeys()) {
            Item out = BlocksColorAPI.getColoredItem(k, null);
            if (out != null && SoapWashableHelper.canCleanColor(out)) {
                var n = BlocksColorAPI.getItemHolderSet(k);
                if (n == null) continue;

                Ingredient ing = Ingredient.of(n);
                List<Ingredient> inputs = List.of(ing, soapClear.soap);

                ItemStack output = out.getDefaultInstance();
                Identifier id = Supplementaries.res("/soap_clean_" + k.replace(":", "_"));
                ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                        ItemStackTemplate.fromNonEmptyStack(output), inputs);
                recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));
            }
        }
        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createTrappedPresentRecipes() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.trapped_presents";
        if (!(getSynced("trapped_present") instanceof TrappedPresentRecipe trapped)) {
            return recipes;
        }

        for (DyeColor color : DyeColor.values()) {
            Ingredient baseShulkerIngredient = Ingredient.of(ModRegistry.PRESENTS.get(color).get());
            ItemStack output = ModRegistry.TRAPPED_PRESENTS.get(color).get().asItem().getDefaultInstance();

            List<Ingredient> inputs = List.of(baseShulkerIngredient, trapped.tripwire);

            Identifier id = Supplementaries.res("/trapped_present_" + color.getName() + "_display");
            ShapelessRecipe shapelessRecipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                    ItemStackTemplate.fromNonEmptyStack(output), inputs);
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), shapelessRecipe));
        }
        Ingredient ingredients = Ingredient.of(ModRegistry.PRESENTS.get(null).get());
        ItemStack output = ModRegistry.TRAPPED_PRESENTS.get(null).get().asItem().getDefaultInstance();

        List<Ingredient> inputs = List.of(ingredients, trapped.tripwire);

        Identifier id = Supplementaries.res("trapped_present_display");
        ShapelessRecipe shapelessRecipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                ItemStackTemplate.fromNonEmptyStack(output), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), shapelessRecipe));
        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createPresentColoringRecipes() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "presents";
        Ingredient ingredients = Ingredient.of(ModRegistry.PRESENTS.get(null).get());
        for (DyeColor color : DyeColor.values()) {
            Item dye = BlocksColorAPI.getColoredItem("dye", color);
            ItemStack output = ModRegistry.PRESENTS.get(color).get().asItem().getDefaultInstance();

            List<Ingredient> inputs = List.of(ingredients, Ingredient.of(dye));

            Identifier id = Supplementaries.res("/present_" + color.getName() + "_display");
            ShapelessRecipe shapelessRecipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                    ItemStackTemplate.fromNonEmptyStack(output), inputs);
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), shapelessRecipe));
        }
        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createSackColoringRecipes() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "sacks";
        Ingredient ingredients = Ingredient.of(ModRegistry.SACK.get());
        for (DyeColor color : DyeColor.values()) {
            Item dye = BlocksColorAPI.getColoredItem("dye", color);
            var output = BlocksColorAPI.changeColor(ModRegistry.SACK.get().asItem(), color);
            if (output == null) {
                break;
                //throw new AssertionError("Change color operation on " + color + "sack failed.");
            }

            List<Ingredient> inputs = List.of(ingredients, Ingredient.of(dye));

            Identifier id = Supplementaries.res("/sack_" + color.getName() + "_display");
            ShapelessRecipe shapelessRecipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                    ItemStackTemplate.fromNonEmptyStack(output.getDefaultInstance()), inputs);
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), shapelessRecipe));
        }
        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createConfettiDye() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "confetti_dye";
        if (!(getSynced("confetti_popper_dye") instanceof ConfettiDyeRecipe confettiDye)) {
            return recipes;
        }
        Ingredient ingredients = confettiDye.confetti;
        for (DyeColor color : DyeColor.values()) {
            Item dye = BlocksColorAPI.getColoredItem("dye", color);
            ItemStack output = ModRegistry.CONFETTI_POPPER.get().getDefaultInstance();
            output.set(ModComponents.CONFETTI_COLORS.get(), ConfettiColors.of(color.getTextureDiffuseColor()));

            List<Ingredient> inputs = List.of(ingredients, Ingredient.of(dye));

            Identifier id = Supplementaries.res("/confetti_" + color.getName() + "_display");
            ShapelessRecipe shapelessRecipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                    ItemStackTemplate.fromNonEmptyStack(output), inputs);
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), shapelessRecipe));
        }
        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createItemLoreRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();

        String group = "item_lore";
        if (!(getSynced("item_lore") instanceof ItemLoreRecipe lore)){
            return recipes;
        }

        ItemStack output = new ItemStack(Items.SLIME_BALL);
        var c = Component.literal("Ew sticky!");
        output.set(DataComponents.LORE, new ItemLore(List.of(c)));

        List<Ingredient> inputs = List.of(Ingredient.of(Items.SLIME_BALL), lore.requiredIngredient);
        Identifier id = Supplementaries.res("/item_lore_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(output), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createRemoveLoreRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "remove_lore";
        if (!(getSynced("item_lore_clear") instanceof ItemLoreRecipe clearLore)) return recipes;

        ItemStack output = new ItemStack(Items.COCOA_BEANS);
        var c = Component.literal("Stinky!");
        ItemStack input = output.copy();
        input.set(DataComponents.LORE, new ItemLore(List.of(c)));

        List<Ingredient> inputs = List.of(Ingredient.of(input.getItem()), clearLore.requiredIngredient);
        Identifier id = Supplementaries.res("/remove_lore_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(output), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createRemoveTrimRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "remove_trim";

        ItemStack output = new ItemStack(Items.IRON_CHESTPLATE);

        List<Ingredient> inputs = List.of(Ingredient.of(output.getItem()), Ingredient.of(ModRegistry.SOAP.get()));
        Identifier id = Supplementaries.res("/remove_trim_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(output), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createSusRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();

        String group = "sus_crafting";
        Ingredient content = Ingredient.of(Items.GOLD_INGOT);
        for (var holder : ClientHelper.getSyncedRecipes(RecipeType.CRAFTING)) {
            if (!(holder.value() instanceof SusRecipe sus)) {
                continue;
            }
            ItemStack output = sus.result.create();
            List<Ingredient> inputs = List.of(sus.ingredient, content);
            Identifier id = Supplementaries.res("/" + Utils.getID(output.getItem()).getPath());
            ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                    ItemStackTemplate.fromNonEmptyStack(output), inputs);
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));
        }
        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createBubbleBlowerChargeRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "bubble_blower";
        if (!(getSynced("bubble_blower_charge") instanceof AddChargeRecipe charge)) return recipes;

        ItemStack ropeArrow = new ItemStack(ModRegistry.BUBBLE_BLOWER.get());

        List<Ingredient> inputs = List.of(charge.targetItem, charge.targetCharge);
        Identifier id = Supplementaries.res("/bubble_blower_charge_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(ropeArrow), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createSafeRecipe() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "safe";
        if (!(getSynced("safe") instanceof SafeRecipe safeRecipe)){
            return recipes;
        }

        ItemStack safe = new ItemStack(ModRegistry.SAFE.get());

        List<Ingredient> inputs = List.of(safeRecipe.requiredShulker, safeRecipe.requiredIngot);

        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
                ItemStackTemplate.fromNonEmptyStack(safe), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, Supplementaries.res("/safe_display")), recipe));

        return recipes;
    }


    private static List<RecipeHolder<? extends CraftingRecipe>> createTippedBambooSpikesRecipes() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "tipped_spikes";

        for (var potionType : BuiltInRegistries.POTION.listElements().toList()) {
            if (!potionType.value().getEffects().isEmpty() && BambooSpikesTippedItem.isPotionValid(
                    new PotionContents(potionType))) {
                recipes.add(makeSpikeRecipe(potionType, group));
            }
        }
        return recipes;
    }

    private static RecipeHolder<ShapelessRecipe> makeSpikeRecipe(Holder<Potion> potionType, String group) {
        ItemStack spikes = ModRegistry.BAMBOO_SPIKES_ITEM.get().getDefaultInstance();
        ItemStack lingeringPotion = PotionContents.createItemStack(Items.LINGERING_POTION, potionType);
        Ingredient spikeIngredient = Ingredient.of(spikes.getItem());
        Ingredient potionIngredient = Ingredient.of(lingeringPotion.getItem());
        List<Ingredient> inputs = List.of(spikeIngredient, potionIngredient);
        ItemStack output = BambooSpikesTippedItem.createItemStack(potionType);
        Identifier id = Supplementaries.res("/tipped_spikes_display_" + potionType.unwrapKey().orElseThrow().identifier().getPath());

        var recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                ItemStackTemplate.fromNonEmptyStack(output), inputs);
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe);
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createFlagFromBanner() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "flag_from_banner";

        for (DyeColor color : DyeColor.values()) {


            ItemStack banner = new ItemStack(BlocksColorAPI.getColoredItem("banner", color));
            ItemStack fullFlag = new ItemStack(ModRegistry.FLAGS.get(color).get());

            BannerPatternLayers patterns = new BannerPatternLayers(
                    List.of(new BannerPatternLayers.Layer(HolderRef.of(BannerPatterns.BASE).getHolder(Utils.hackyGetRegistryAccess()),
                            color == DyeColor.WHITE ? DyeColor.BLACK : DyeColor.WHITE))
            );

            banner.set(DataComponents.BANNER_PATTERNS, patterns);
            fullFlag.set(DataComponents.BANNER_PATTERNS, patterns);

            Ingredient emptyFlag = Ingredient.of(ModRegistry.FLAGS.get(color).get());
            List<Ingredient> inputs = List.of(emptyFlag, Ingredient.of(banner.getItem()));
            Identifier id = Supplementaries.res("/flag_from_banner_display_" + color.getName());

            ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                    ItemStackTemplate.fromNonEmptyStack(fullFlag), inputs);
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));
        }

        return recipes;
    }

    private static List<RecipeHolder<? extends CraftingRecipe>> createBlackboardDuplicate() {
        List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
        String group = "supplementaries.blackboard_duplicate";

        ItemStack blackboard = getTroll();

        Ingredient emptyBoard = Ingredient.of(ModRegistry.BLACKBOARD_ITEM.get());
        Ingredient fullBoard = Ingredient.of(blackboard.getItem());
        List<Ingredient> inputs = List.of(emptyBoard, fullBoard);
        Identifier id = Supplementaries.res("/blackboard_duplicate_display");
        ShapelessRecipe recipe = new ShapelessRecipe(DISPLAY_INFO, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.BUILDING, group),
                ItemStackTemplate.fromNonEmptyStack(blackboard), inputs);
        recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe));

        return recipes;
    }

    private static ItemStack getTroll() {
        ItemStack blackboard = new ItemStack(ModRegistry.BLACKBOARD_ITEM.get());
        CompoundTag com = new CompoundTag();

        byte[][] pixels = new byte[][]{
                {0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 1, 1, 1, 1, 0, 0, 0, 1, 0},
                {0, 0, 1, 0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 1, 0},
                {0, 0, 1, 0, 0, 1, 1, 1, 0, 1, 1, 1, 0, 0, 1, 0},
                {0, 0, 1, 0, 0, 1, 1, 0, 1, 1, 0, 1, 0, 0, 1, 0},
                {0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 1, 0},
                {0, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 0},
                {0, 0, 1, 0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 0, 0},
                {0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0, 1, 0, 1, 0, 0},
                {0, 0, 1, 0, 0, 1, 1, 0, 1, 0, 1, 0, 0, 1, 0, 0},
                {0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0, 0},
                {0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 0, 0, 0},
                {0, 0, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 0, 0, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 1, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0}};
        blackboard.set(ModComponents.BLACKBOARD.get(), new BlackboardData(pixels, false, false));
        return blackboard;
    }

    private static ItemStack getSans() {
        ItemStack blackboard = new ItemStack(ModRegistry.BLACKBOARD_ITEM.get());
        CompoundTag com = new CompoundTag();

        byte[][] pixels = new byte[][]{
                {0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0},
                {0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0},
                {0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 1, 0},
                {0, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 1, 0, 0, 1, 0},
                {0, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 1, 1, 1, 0, 1},
                {0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
                {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 1, 0, 1},
                {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1, 0, 1},
                {0, 1, 0, 0, 0, 0, 0, 3, 0, 0, 0, 1, 1, 1, 0, 1},
                {0, 1, 0, 0, 0, 3, 3, 3, 3, 0, 0, 1, 0, 1, 0, 1},
                {0, 1, 0, 0, 3, 0, 3, 0, 3, 0, 0, 1, 1, 0, 1, 0},
                {0, 0, 1, 0, 0, 0, 3, 3, 3, 0, 1, 1, 0, 0, 1, 0},
                {0, 0, 1, 0, 0, 0, 0, 3, 0, 0, 0, 0, 0, 1, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0},
                {0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 0}};
        blackboard.set(ModComponents.BLACKBOARD.get(), new BlackboardData(pixels, false, false));
        return blackboard;
    }


    public static void registerCraftingRecipes(RecipeSpecialDisplayOutput<CraftingRecipe> registry) {
        registerRecipes(RecipeBookCategories.CRAFTING_MISC, registry);
        registerRecipes(RecipeBookCategories.CRAFTING_BUILDING_BLOCKS, registry);
        registerRecipes(RecipeBookCategories.CRAFTING_EQUIPMENT, registry);
    }


    public static void registerRecipes(RecipeBookCategory category, RecipeSpecialDisplayOutput<CraftingRecipe> registry) {
        if (category == RecipeBookCategories.CRAFTING_MISC) {
            //these config checks aren't even needed anymore
            registry.add("bamboo_spikes_tipped", SpecialRecipeDisplays::createTippedBambooSpikesRecipes);
            registry.add("flags/flag_from_banner", SpecialRecipeDisplays::createFlagFromBanner);
            registry.add("safe", SpecialRecipeDisplays::createSafeRecipe);
            registry.add("antique_map", SpecialRecipeDisplays::createAntiqueMapRecipe);
            registry.add("antique_book", SpecialRecipeDisplays::createAntiqueBookRecipe);
            registry.add("suppsquared:sack_dye", SpecialRecipeDisplays::createSackColoringRecipes);
            registry.add("item_lore", SpecialRecipeDisplays::createItemLoreRecipe);
            registry.add("item_lore_clear", SpecialRecipeDisplays::createRemoveLoreRecipe);
            registry.add("soap/clear", SpecialRecipeDisplays::createSoapCleanRecipe);
            registry.add("soap/clear", SpecialRecipeDisplays::createRemoveTrimRecipe);
            registry.add("present_dye", SpecialRecipeDisplays::createPresentColoringRecipes);
            registry.add("trapped_present", SpecialRecipeDisplays::createTrappedPresentRecipes);
            registry.add(SpecialRecipeDisplays::createSusRecipe);
            registry.add("confetti_popper_dye", SpecialRecipeDisplays::createConfettiDye);

        } else if (category == RecipeBookCategories.CRAFTING_BUILDING_BLOCKS) {
            registry.add("blackboard_duplicate", SpecialRecipeDisplays::createBlackboardDuplicate);
        } else if (category == RecipeBookCategories.CRAFTING_EQUIPMENT) {
            registry.add("rope_arrow_create", SpecialRecipeDisplays::createRopeArrowCreateRecipe);
            registry.add("rope_arrow_add", SpecialRecipeDisplays::createRopeArrowAddRecipe);
            registry.add("bubble_blower_charge", SpecialRecipeDisplays::createBubbleBlowerChargeRecipe);
        }
    }
}
