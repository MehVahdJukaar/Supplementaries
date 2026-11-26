package net.mehvahdjukaar.supplementaries.reg;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacement;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacementsAPI;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.misc.Registrator;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.set.BlockSetAPI;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.*;
import net.mehvahdjukaar.supplementaries.common.events.overrides.SuppAdditionalPlacement;
import net.mehvahdjukaar.supplementaries.common.items.*;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.BuzzierBeesCompat;
import net.mehvahdjukaar.supplementaries.integration.CaveEnhancementsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import net.mehvahdjukaar.supplementaries.common.items.BlockItemWithHint;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

@SuppressWarnings("ConstantConditions")
//this is just stuff that could have been in registry class. split to make classes smaller
public class RegUtils {

    protected static final BlockBehaviour.StatePredicate NEVER = (state, reader, pos) -> false;

    public static void initDynamicRegistry() {
        BlockSetAPI.addDynamicRegistration(Supplementaries.MOD_ID, RegUtils::registerSignPostItems,
                BuiltInRegistries.ITEM);
        BlockSetAPI.addDynamicRegistration(Supplementaries.MOD_ID, RegUtils::registerCannonBoatItems,
                BuiltInRegistries.ITEM);
        RegHelper.addExtraBEBlockStatesRegistration(event -> {
            event.addBlocks(BlockEntityType.SKULL, ModRegistry.SPIDER_SKULL_BLOCK.get(), ModRegistry.SPIDER_SKULL_BLOCK_WALL.get());
        });
    }

    public static void registerAdditionalPlacements() {
        //register placeable items. just static ones

        AdditionalItemPlacementsAPI.registerSimplePlacement(ModRegistry.PANCAKE_ITEM.get(), ModRegistry.PANCAKE.get());

        if (CommonConfigs.Tweaks.PLACEABLE_STICKS.get()) {
            AdditionalItemPlacementsAPI.registerPlacement(Items.STICK, new SuppAdditionalPlacement(ModRegistry.STICK_BLOCK.get()));
        }
        if (CommonConfigs.Tweaks.PLACEABLE_RODS.get()) {
            AdditionalItemPlacementsAPI.registerPlacement(Items.BLAZE_ROD, new SuppAdditionalPlacement(ModRegistry.BLAZE_ROD_BLOCK.get()));
            AdditionalItemPlacementsAPI.registerPlacement(Items.BREEZE_ROD, new SuppAdditionalPlacement(ModRegistry.BREEZE_ROD_BLOCK.get()));
        }
        if (CommonConfigs.Tweaks.PLACEABLE_GUNPOWDER.get()) {
            AdditionalItemPlacementsAPI.registerPlacement(Items.GUNPOWDER, new SuppAdditionalPlacement(ModRegistry.GUNPOWDER_BLOCK.get()));
        }

        if (CommonConfigs.Tools.LUNCH_BOX_PLACEABLE.get()) {
            AdditionalItemPlacementsAPI.registerPlacement(ModRegistry.LUNCH_BASKET_ITEM.get(), new AdditionalItemPlacement(ModRegistry.LUNCH_BASKET.get()) {
                @Override
                public InteractionResult overrideUseOn(UseOnContext pContext, FoodProperties foodProperties) {
                    if (!pContext.getPlayer().isSecondaryUseActive()) return InteractionResult.PASS;
                    ItemStack basket = pContext.getItemInHand();
                    var content = basket.get(ModComponents.LUNCH_BASKET_CONTENT.get());
                    if (content != null && content.canEatFrom()) return InteractionResult.PASS;
                    return super.overrideUseOn(pContext, foodProperties);
                }
            });
        }
    }

    public static <T extends Item> Supplier<T> regItem(String name, Function<Item.Properties, T> factory) {
        return RegHelper.registerItem(Supplementaries.res(name), factory);
    }

    public static <T extends Item> RegSupplier<T> regItem(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        return RegHelper.registerItem(Supplementaries.res(name), factory, properties);
    }

    public static <T extends Item> RegSupplier<T> regBlockItem(String name, Function<Item.Properties, T> factory) {
        return regBlockItem(name, factory, new Item.Properties());
    }

    public static <T extends Item> RegSupplier<T> regBlockItem(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        return RegHelper.registerBlockItem(Supplementaries.res(name), factory, properties);
    }

    //lazy
    public static <T extends Item> Supplier<T> regItem(String name, Function<Item.Properties, T> factory, Supplier<Item.Properties> properties) {
        Identifier id = Supplementaries.res(name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        return RegHelper.register(id, () -> factory.apply(properties.get().setId(key)), Registries.ITEM);
    }

    public static <T extends BlockEntityType<E>, E extends BlockEntity> Supplier<T> regTile(String name, Supplier<T> sup) {
        return RegHelper.registerBlockEntityType(Supplementaries.res(name), sup);
    }

    public static <T extends Block> RegSupplier<T> regBlock(String name, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> properties) {
        return RegHelper.registerBlock(Supplementaries.res(name), factory, properties);
    }

    public static <T extends Block> RegSupplier<T> regWithItem(String name, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> properties) {
        return regWithItem(name, factory, properties, new Item.Properties());
    }

    public static <T extends Block> RegSupplier<T> regWithItem(String name, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> properties, Item.Properties itemProperties) {
        RegSupplier<T> block = regBlock(name, factory, properties);
        regBlockItem(name, block, itemProperties);
        return block;
    }

    private static final String CANDLE_HOLDER_HINT = "message.supplementaries.candle_holder";


    public static <T extends Block> RegSupplier<T> regWithHintItem(String name, String hintKey, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> properties) {
        RegSupplier<T> block = regBlock(name, factory, properties);

        regBlockItem(name, p -> new BlockItemWithHint(block.get(), p, hintKey));
        return block;
    }

    public static <T extends Block> RegSupplier<T> regWithHintItem(String name, Supplier<Component> hint, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> properties) {
        RegSupplier<T> block = regBlock(name, factory, properties);
        regBlockItem(name, p -> new BlockItemWithHint(block.get(), p, hint));
        return block;
    }

    public static RegSupplier<BlockItem> regBlockItem(String name, Supplier<? extends Block> blockSup, Item.Properties properties) {
        return RegHelper.registerBlockItem(Supplementaries.res(name), blockSup, properties);
    }


    //candle holders
    public static Map<DyeColor, Supplier<Block>> registerCandleHolders(Identifier baseName) {
        return registerCandleHolders(baseName, CandleHolderBlock::getDefaultParticleOffsets);
    }

    public static Map<DyeColor, Supplier<Block>> registerCandleHolders(Identifier baseName,
                                                                       Function<BlockState, List<Vec3>> particleOffsets) {
        Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap<>();

        Supplier<BlockBehaviour.Properties> prop = () -> BlockBehaviour.Properties.of()
                .noCollision()
                .pushReaction(PushReaction.DESTROY)
                .noOcclusion()
                .instabreak()
                .sound(SoundType.LANTERN);

        Supplier<Block> block = RegHelper.registerBlock(baseName,
                p -> new CandleHolderBlock(null, p, particleOffsets), prop);
        RegHelper.registerBlockItem(baseName, p -> new BlockItemWithHint(block.get(), p, CANDLE_HOLDER_HINT), new Item.Properties());
        map.put(null, block);

        for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
            String name = baseName.getPath() + "_" + color.getName();
            Supplier<Block> coloredBlock = RegHelper.registerBlock(baseName.withPath(name),
                    p -> new CandleHolderBlock(color, p, particleOffsets), prop
            );
            RegHelper.registerBlockItem(baseName.withPath(name),
                    p -> new BlockItemWithHint(coloredBlock.get(), p, CANDLE_HOLDER_HINT), new Item.Properties());
            map.put(color, coloredBlock);
        }
        ModRegistry.ALL_CANDLE_HOLDERS.addAll(map.values());

        if (CompatHandler.BUZZIER_BEES) {
            BuzzierBeesCompat.registerCandle(baseName, particleOffsets);
        }
        if (CompatHandler.CAVE_ENHANCEMENTS) {
            CaveEnhancementsCompat.registerCandle(baseName, particleOffsets);
        }
        return map;
    }


    //just ceiling buntings will be returned here
    public static Map<DyeColor, Supplier<Block>> registerBuntings(String baseName) {
        Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap<>();
        for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
            Supplier<BlockBehaviour.Properties> prop = () -> BlockBehaviour.Properties.of()
                    .ignitedByLava()
                    .mapColor(color.getMapColor())
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.WOOL);
            Supplier<Block> wallBlock = regBlock(baseName + "_wall_" + color.getName(),
                    p -> new BuntingWallBlock(color, p), prop);

            Supplier<Block> ceilingBlock = regBlock(baseName + "_" + color.getName(),
                    p -> new BuntingCeilingBlock(color, p), prop);
            map.put(color, ceilingBlock);
            ModRegistry.BUNTING_WALL_BLOCKS.put(color, wallBlock);

            Supplier<Item> item = regBlockItem(baseName + "_" + color.getName(), p -> new BuntingItem(color, ceilingBlock.get(), wallBlock.get(), p,
                    Direction.UP), new Item.Properties());
            ModRegistry.BUNTING_ITEMS.put(color, item);
        }
        return map;
    }

    //flags
    public static Map<DyeColor, Supplier<Block>> registerFlags(String baseName) {
        Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap<>();

        for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
            String name = baseName + "_" + color.getName();
            Supplier<Block> block = regBlock(name, p -> new FlagBlock(color, p), () -> BlockBehaviour.Properties.of()
                            .ignitedByLava()
                            .mapColor(color.getMapColor())
                            .strength(1.0F)
                            .noOcclusion()
                    .sound(SoundType.WOOD));
            map.put(color, block);

            regBlockItem(name, p -> new FlagItem(block.get(), p), new Item.Properties()
                    .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
                    .stacksTo(16));
        }
        return map;
    }

    //presents
    public static Map<DyeColor, Supplier<Block>> registerPresents(
            String baseName, BiFunction<DyeColor, BlockBehaviour.Properties, Block> presentFactory,
            BiFunction<Block, Item.Properties, PresentItem> itemFactory) {
        Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap<>();

        Supplier<Block> block = regBlock(baseName, p -> presentFactory.apply(null, p),
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .pushReaction(PushReaction.DESTROY)
                        .strength(0.5F)
                        .sound(ModSounds.PRESENT));
        map.put(null, block);
        regBlockItem(baseName, p -> itemFactory.apply(block.get(), p));


        for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
            String name = baseName + "_" + color.getName();
            Supplier<Block> bb = regBlock(name, p -> presentFactory.apply(color, p),
                    () -> BlockBehaviour.Properties.of()
                            .mapColor(color.getMapColor())
                            .pushReaction(PushReaction.DESTROY)
                            .strength(0.5F)
                            .sound(ModSounds.PRESENT)
            );
            map.put(color, bb);
            //item

            regBlockItem(name, p -> itemFactory.apply(bb.get(), p));
        }
        return map;
    }

    //sign posts
    private static void registerSignPostItems(Registrator<Item> event) {
        for (WoodType wood : WoodTypeRegistry.INSTANCE) {
            var id = Supplementaries.res(wood.getVariantId(ModConstants.WAY_SIGN_NAME));
            SignPostItem item = new SignPostItem(ModRegistry.WAY_SIGN_WALL.get(),
                    new Item.Properties().stacksTo(16).useItemDescriptionPrefix()
                            .setId(ResourceKey.create(Registries.ITEM, id)), wood);
            wood.addChild("supplementaries:way_sign", item);
            event.register(id, item);
            ModRegistry.WAY_SIGN_ITEMS.put(wood, item);
        }
    }

    private static void registerCannonBoatItems(Registrator<Item> event) {
        for (WoodType wood : WoodTypeRegistry.INSTANCE) {
            if (wood.getChild("boat") != null) {
                // bamboo-like woods register as "cannon_raft" instead of "cannon_boat".
                // the child key stays constant so block type swap recipes still resolve across woods.
                var id = Supplementaries.res(wood.getVariantId(ModConstants.cannonBoatBaseName(wood)));
                CannonBoatItem item = new CannonBoatItem(new Item.Properties().stacksTo(1)
                        .setId(ResourceKey.create(Registries.ITEM, id)), wood);
                wood.addChild("supplementaries:cannon_boat", item);
                event.register(id, item);
                ModRegistry.CANNON_BOAT_ITEMS.put(wood, item);
            }
        }
    }

    public static Map<DyeColor, Supplier<Block>> registerAwnings(String baseName) {
        Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap<>();
        Supplier<Block> defAwning = regBlock(baseName, p -> new AwningBlock(null, p), () -> BlockBehaviour.Properties.of()
                        .ignitedByLava()
                        .mapColor(MapColor.SAND)
                        .strength(1.0F)
                        .noOcclusion()
                .sound(SoundType.WOOL));
        map.put(null, defAwning);
        regBlockItem(baseName, p -> new BlockItem(defAwning.get(), p));
        for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
            String name = baseName + "_" + color.getName();
            Supplier<Block> block = regBlock(name, p -> new AwningBlock(color, p), () -> BlockBehaviour.Properties.of()
                            .ignitedByLava()
                            .mapColor(color.getMapColor())
                            .strength(1.0F)
                            .noOcclusion()
                    .sound(SoundType.WOOL));
            map.put(color, block);

            regBlockItem(name, p -> new BlockItem(block.get(), p));
        }
        return map;
    }
}