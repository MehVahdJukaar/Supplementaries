package net.mehvahdjukaar.supplementaries.configs;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigBuilder;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigType;
import net.mehvahdjukaar.moonlight.api.platform.configs.ModConfigHolder;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.entities.BombEntity;
import net.mehvahdjukaar.supplementaries.common.utils.BlockPredicate;
import net.mehvahdjukaar.supplementaries.dynamicpack.GenMode;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.MapAtlasCompat;
import net.mehvahdjukaar.supplementaries.reg.ModConstants;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class CommonConfigs {

    public static final ModConfigHolder CONFIG_HOLDER;
    private static final WeakReference<ConfigBuilder> builderReference;


    private static final Supplier<Boolean> TRUE = () -> true;
    private static final Supplier<Boolean> FALSE = () -> false;
    private static final Supplier<Double> ZERO = () -> 0d;
    public static Predicate<Block> xpBottlingOverride = EnchantingTableBlock.class::isInstance;
    private static Supplier<Holder.Reference<Block>> ropeOverride = () -> null;
    private static boolean stasisEnabled = true;

    static {
        ConfigBuilder builder = ConfigBuilder.create(Supplementaries.MOD_ID, ConfigType.COMMON_SYNCED);

        builderReference = new WeakReference<>(builder);

        //order matters
        Functional.init();
        Tools.init();
        Redstone.init();
        Building.init();
        General.init();
        Tweaks.init();

        builder.onChange(CommonConfigs::onRefresh);

        CONFIG_HOLDER = builder.build();
        CONFIG_HOLDER.forceLoad();
    }

    private static void onRefresh() {
        //this isn't safe. refresh could happen sooner than item registration for fabric
        ropeOverride = Suppliers.memoize(() -> {
            if (Functional.ROPE_OVERRIDE == null) return null;
            var o = BuiltInRegistries.BLOCK.getHolder(ResourceKey.create(Registries.BLOCK, Functional.ROPE_OVERRIDE.get()));
            if (o.isPresent() && o.get().value() != ModRegistry.ROPE.get()) {
                return o.get();
            }
            return null;
        });

        String xp = Tweaks.BOTTLING_TARGET.get();
        if (xp.isEmpty()) xpBottlingOverride = EnchantingTableBlock.class::isInstance;
        else xpBottlingOverride = b -> b == Suppliers.memoize(() ->
                BuiltInRegistries.BLOCK.get(ResourceLocation.parse(xp)));

        stasisEnabled = Tools.STASIS_ENABLED.get() && (Tools.SLINGSHOT_ENABLED.get() || Tools.BUBBLE_BLOWER_ENABLED.get());
    }

    @Nullable
    public static Block getSelectedRope() {
        var override = getRopeOverride();
        if (override != null) return override.value();
        else if (Functional.ROPE_ENABLED.get()) return ModRegistry.ROPE.get();
        return null;
    }

    @Nullable
    public static Holder.Reference<Block> getRopeOverride() {
        return ropeOverride.get();
    }

    public static boolean stasisEnabled() {
        return stasisEnabled;
    }

    public static double getRedMerchantSpawnMultiplier() {
        return Tools.BOMB_ENABLED.get() ? General.RED_MERCHANT_SPAWN_MULTIPLIER.get() : 0;
    }

    public static boolean isEnabled(String key) {
        if (!CONFIG_HOLDER.isLoaded()) throw new AssertionError("Config isn't loaded. How?");
        return switch (key) {
            case ModConstants.GLOBE_SEPIA_NAME -> Building.GLOBE_SEPIA.get();
            case ModConstants.NETHERITE_DOOR_NAME -> Building.NETHERITE_DOOR_ENABLED.get();
            case ModConstants.NETHERITE_TRAPDOOR_NAME -> Building.NETHERITE_TRAPDOOR_ENABLED.get();
            case ModConstants.KEY_NAME ->
                    Building.NETHERITE_DOOR_ENABLED.get() || Building.NETHERITE_TRAPDOOR_ENABLED.get() || Functional.SAFE_ENABLED.get();
            default -> CONFIG_HOLDER.isFeatureEnabled(key);
        };
    }

    public static void init() {
        var toggles = CONFIG_HOLDER.getFeatureToggles();
        if (toggles.isEmpty()) return;
        int disabled = 0;
        for (var c : toggles.values()) {
            if (!c.get()) disabled++;
        }
        float percentage = disabled / (float) toggles.size();
        if (percentage > 0.66f) {
            Supplementaries.LOGGER.error("You have disabled more than {}% of Supplementaries content. Consider uninstalling the mod", String.format("%.0f", percentage * 100));
        }
    }


    public enum SlimedJumpMode {
        NEVER, ALWAYS, NORMAL_DIFFICULTY, HARD_DIFFICULTY;

        public boolean isOn(Level level) {
            var diff = level.getDifficulty();
            return switch (this) {
                case NEVER -> false;
                case ALWAYS -> true;
                case NORMAL_DIFFICULTY -> diff == Difficulty.NORMAL || diff == Difficulty.HARD;
                case HARD_DIFFICULTY -> diff == Difficulty.HARD;
            };
        }
    }


    public enum Hands {
        MAIN_HAND, OFF_HAND, BOTH, NONE
    }


    public enum DeathMarkerMode {
        OFF, WITH_COMPASS, ALWAYS;

        public boolean isOn(Player player) {
            return switch (this) {
                case OFF -> false;
                case ALWAYS -> true;
                case WITH_COMPASS -> {
                    if (CompatHandler.MAPATLAS && MapAtlasCompat.canPlayerSeeDeathMarker(player)) {
                        yield true;
                    }
                    yield player.getInventory().hasAnyMatching(i -> i.is(Items.RECOVERY_COMPASS));
                }
            };
        }
    }


    public enum ReplaceTableMode {
        REPLACE,
        NONE,
        REMOVE
    }

    public enum TNTMode {
        IGNITE,
        IGNITE_ON_IMPACT,
        NONE
    }

    public static class Redstone {

        public static final Supplier<Boolean> SPEAKER_BLOCK_ENABLED;
        public static final Supplier<Integer> SPEAKER_RANGE;
        public static final Supplier<Integer> SPEAKER_BLOCK_MAX_TEXT;
        public static final Supplier<Boolean> SPEAKER_NARRATOR;
        public static final Supplier<Boolean> BELLOWS_ENABLED;
        public static final Supplier<Integer> BELLOWS_PERIOD;
        public static final Supplier<Integer> BELLOWS_POWER_SCALING;
        public static final Supplier<Double> BELLOWS_MAX_VEL;
        public static final Supplier<Double> BELLOWS_BASE_VEL_SCALING;
        public static final Supplier<Integer> BELLOWS_RANGE;
        public static final Supplier<Boolean> PISTON_LAUNCHER_ENABLED;
        public static final Supplier<Double> LAUNCHER_VEL;
        public static final Supplier<Integer> LAUNCHER_HEIGHT;
        public static final Supplier<Boolean> ENDERMAN_HEAD_ENABLED;
        public static final Supplier<Boolean> ENDERMAN_HEAD_DROP;
        public static final Supplier<Integer> ENDERMAN_HEAD_INCREMENT;
        public static final Supplier<Boolean> ENDERMAN_HEAD_WORKS_FROM_ANY_SIDE;
        public static final Supplier<Boolean> TURN_TABLE_ENABLED;
        public static final Supplier<Boolean> TURN_TABLE_SHUFFLE;
        public static final Supplier<Boolean> TURN_TABLE_ROTATE_ENTITIES;
        public static final Supplier<Boolean> WIND_VANE_ENABLED;
        public static final Supplier<Boolean> CLOCK_ENABLED;
        public static final Supplier<Boolean> ILLUMINATOR_ENABLED;
        public static final Supplier<Boolean> CRANK_ENABLED;
        public static final Supplier<Boolean> FAUCET_ENABLED;
        public static final Supplier<Boolean> FAUCET_FILL_ENTITIES;
        public static final Supplier<Boolean> FAUCET_DROP_ITEMS;
        public static final Supplier<Boolean> COG_BLOCK_ENABLED;
        public static final Supplier<Boolean> GOLD_TRAPDOOR_ENABLED;
        public static final Supplier<Boolean> GOLD_DOOR_ENABLED;
        public static final Supplier<Boolean> LOCK_BLOCK_ENABLED;
        public static final Supplier<Boolean> DISPENSER_MINECART_ENABLED;
        public static final Supplier<Boolean> DISPENSER_MINECART_ANGLE;
        public static final Supplier<Boolean> RELAYER_ENABLED;
        public static final Supplier<Boolean> GROUPER_ENABLED;
        public static final Supplier<Boolean> GROUPER_ENTITIES;
        public static final Supplier<Boolean> CRYSTAL_DISPLAY_ENABLED;
        public static final Supplier<Boolean> CRYSTAL_DISPLAY_CHAINED;
        public static final Supplier<Boolean> PULLEY_ENABLED;
        public static final Supplier<Boolean> PULLEY_CONTINUOUS;
        public static final Supplier<Boolean> COOPERATIVE_PULLEYS;
        public static final Supplier<Integer> PULLEY_PULL_LIMIT;
        public static final Supplier<Integer> PULLEY_PULL_INTERVAL;
        public static final Supplier<Double> MINESHAFT_ELEVATOR;

        static {
            ConfigBuilder builder = builderReference.get();

            builder.icon("minecraft:redstone").push("redstone");

            builder.push("speaker_block");
            SPEAKER_BLOCK_ENABLED = builder.mainFeature();
            SPEAKER_NARRATOR = builder.comment("Enable/disable speaker block narrator mode")
                    .define("narrator_enabled", true);
            SPEAKER_BLOCK_MAX_TEXT = builder.comment("Max text")
                    .define("max_text", 32, 0, 10000);
            SPEAKER_RANGE = builder.comment("Maximum block range")
                    .define("range", 64, 0, 100000000);
            builder.pop();

            builder.push("bellows");
            BELLOWS_ENABLED = builder.mainFeature();
            BELLOWS_PERIOD = builder.comment("""
                            bellows pushes air following this equation:\s
                            air=(sin(2PI*ticks/period)<0), with period = base_period-(redstone_power-1)*power_scaling\s
                            represents base period at 1 power""")
                    .define("base_period", 78, 1, 512);
            BELLOWS_POWER_SCALING = builder.comment("how much the period changes in relation to the block redstone power")
                    .define("power_scaling", 3, 0, 128);
            BELLOWS_BASE_VEL_SCALING = builder.comment("""
                            velocity increase uses this equation:\s
                            vel = base_vel*((range-entity_distance)/range) with base_vel = base_velocity_scaling/period\s
                            note that the block will push further the faster it's pulsing""")
                    .define("base_velocity_scaling", 5.0, 0.0, 64);
            BELLOWS_MAX_VEL = builder.comment("entities with velocity greater than this won't be pushed")
                    .define("power_scaling", 2.0, 0.0, 16);
            BELLOWS_RANGE = builder.comment("maximum range")
                    .comment("note that it will still only keep alive the two fire blocks closer to it")
                    .define("range", 5, 0, 16);
            builder.pop();

            builder.push("spring_launcher");
            PISTON_LAUNCHER_ENABLED = builder.mainFeature();
            LAUNCHER_VEL = builder.comment("spring launcher launch speed")
                    .define("velocity", 1.5D, 0, 16);
            LAUNCHER_HEIGHT = builder.comment("fall distance needed to trigger the automatic spring launch")
                    .define("fall_height_required", 5, 0, 512);
            builder.pop();

            builder.push("enderman_head");
            ENDERMAN_HEAD_ENABLED = builder.mainFeature();
            ENDERMAN_HEAD_DROP = builder.define("drop_head", true);
            ENDERMAN_HEAD_INCREMENT = builder.comment("Time to increase 1 power level when being looked at")
                    .define("ticks_to_increase_power", 15, 0, 10000);
            ENDERMAN_HEAD_WORKS_FROM_ANY_SIDE = builder.comment("do enderman heads work when looked from any side?")
                    .define("work_from_any_side", false);
            builder.pop();

            builder.push("turn_table");
            TURN_TABLE_ENABLED = builder.mainFeature();
            TURN_TABLE_ROTATE_ENTITIES = builder.comment("can rotate entities standing on it?")
                    .define("rotate_entities", true);
            TURN_TABLE_SHUFFLE = builder.comment("Allows turn table to shuffle containers content when rotated over horizontal axis")
                    .define("shuffle_containers", true);
            builder.pop();

            builder.push("pulley_block");
            builder.comment("Pulleys are automatically disabled if 'rope' feature is disabled");
            PULLEY_ENABLED = builder.dependsOn(Functional.ROPE_ENABLED).mainFeature();
            PULLEY_CONTINUOUS = builder.comment("""
                            If true, pulleys retract their rope chain over multiple ticks, animating each block via vanilla moving-piston entities.\s
                            Connected blocks become moving blocks (so they push entities, drop sand etc) and multiple pulleys can cooperate to pull a single heavy contraption, useful for elevators.\s
                            If false, the original instant retraction behavior is used.""")
                    .define("continuous_retraction", true);
            COOPERATIVE_PULLEYS = builder.comment("""
                            If true, multiple pulleys firing on the same tick with the same period and push direction \
                            can pool their pull budget into one structure resolve, letting two ropes share a wide \
                            elevator platform. Only relevant when 'continuous_retraction' is enabled.""")
                    .define("cooperative_pulleys", true);
            PULLEY_PULL_LIMIT = builder.comment("""
                            Maximum number of NON-rope blocks a single pulley can drag (the anchor and anything \
                            sticky-attached to it). Rope segments don't count toward this. Cooperating pulleys \
                            pool their budgets: two pulleys can pull twice this many blocks together.""")
                    .define("pull_limit", 8, 1, 128);
            PULLEY_PULL_INTERVAL = builder.comment("""
                            Ticks to wait between unit pulls when continuous_retraction is enabled.\s
                            Lower = faster pulley. Minimum 2 ticks because each animation takes that long to play out, going lower has no effect.""")
                    .define("pull_interval", 4, 2, 100);
            MINESHAFT_ELEVATOR = builder.comment("Chance for a new mineshaft elevator piece to spawn")
                    .define("mineshaft_elevator", 0.035, 0, 1);
            builder.pop();

            builder.push("dispenser_minecart");
            DISPENSER_MINECART_ENABLED = builder.mainFeature();
            DISPENSER_MINECART_ANGLE = builder.comment("Makes projectiles shot from dispenser minecart retain the minecart velocity and be shot at an angle when the minecart is on a rail slope")
                    .define("adjust_projectile_angle", true);
            builder.pop();

            builder.push("faucet");
            FAUCET_ENABLED = builder.mainFeature();
            FAUCET_DROP_ITEMS = builder.comment("Turn off to prevent faucets from dropping items")
                    .define("spill_items", true);
            FAUCET_FILL_ENTITIES = builder.comment("Allows faucets to fill entities inventories")
                    .define("fill_entities_below", false);
            builder.pop();

            builder.push("crystal_display");
            CRYSTAL_DISPLAY_ENABLED = builder.mainFeature();
            CRYSTAL_DISPLAY_CHAINED = builder.comment("Allows chaining 2 crystal displays, letting one power the other to its left IF its own power exceeds 10. " +
                            "Given power will be its own divided by 10. Note that to work the decimal display must NOT have power directly behind it. Doing so will override the behavior to non chaining mode")
                    .define("chaining", true);
            builder.pop();

            WIND_VANE_ENABLED = builder.feature(ModConstants.WIND_VANE_NAME);
            CLOCK_ENABLED = builder.feature(ModConstants.CLOCK_BLOCK_NAME);
            ILLUMINATOR_ENABLED = builder.feature(ModConstants.REDSTONE_ILLUMINATOR_NAME);
            CRANK_ENABLED = builder.feature(ModConstants.CRANK_NAME);
            COG_BLOCK_ENABLED = builder.feature(ModConstants.COG_BLOCK_NAME);
            GOLD_DOOR_ENABLED = builder.feature(ModConstants.GOLD_DOOR_NAME);
            GOLD_TRAPDOOR_ENABLED = builder.feature(ModConstants.GOLD_TRAPDOOR_NAME);
            LOCK_BLOCK_ENABLED = builder.feature(ModConstants.LOCK_BLOCK_NAME);
            RELAYER_ENABLED = builder.feature(ModConstants.RELAYER_NAME);

            builder.push(ModConstants.GROUPER_NAME);
            GROUPER_ENABLED = builder.mainFeature();
            GROUPER_ENTITIES = builder.comment("Lets groupers compare entities on their sides when both sides are air or liquid. " +
                            "Same entity type gives weak power. Full power needs an exact match: same dropped item or item frame item, same mob variant, villager profession or name tag")
                    .define("compare_entities", true);
            builder.pop();

            builder.pop();
        }

        public static void init() {
        }

    }

    public static class Building {
        public static final Supplier<Boolean> SPIDER_HEAD_ENABLED;
        public static final Supplier<Boolean> BARNACLES_ENABLED;
        public static final Supplier<Boolean> BLACKBOARD_ENABLED;
        public static final Supplier<Boolean> BLACKBOARD_COLOR;
        public static final Supplier<BlackboardBlock.UseMode> BLACKBOARD_MODE;
        public static final Supplier<Boolean> BLACKBOARD_CONNECTED_GUI;
        public static final Supplier<Boolean> GOLD_BARS_ENABLED;
        public static final Supplier<Boolean> IRON_GATE_ENABLED;
        public static final Supplier<Boolean> DOUBLE_IRON_GATE;
        public static final Supplier<Boolean> CONSISTENT_GATE;
        public static final Supplier<Boolean> ASH_ENABLED;
        public static final Supplier<Boolean> ASH_FROM_MOBS;
        public static final Supplier<Double> ASH_BURN_CHANCE;
        public static final Supplier<Boolean> ASH_RAIN;
        public static final Supplier<Boolean> BASALT_ASH_ENABLED;
        public static final Supplier<Boolean> SUGAR_CUBE_ENABLED;
        public static final Supplier<Integer> SUGAR_BLOCK_HORSE_SPEED_DURATION;
        public static final Supplier<Boolean> ITEM_SHELF_ENABLED;
        public static final Supplier<Boolean> ITEM_SHELF_LADDER;
        public static final Supplier<Boolean> NOTICE_BOARD_ENABLED;
        public static final Supplier<Boolean> NOTICE_BOARDS_UNRESTRICTED;
        public static final Supplier<Boolean> NOTICE_BOARD_GUI;
        public static final Supplier<Boolean> FLAG_ENABLED;
        public static final Supplier<Boolean> FLAG_POLE;
        public static final Supplier<Integer> FLAG_POLE_LENGTH;
        public static final Supplier<Boolean> GOBLET_ENABLED;
        public static final Supplier<Boolean> GOBLET_DRINK;
        public static final Supplier<Boolean> PLANTER_ENABLED;
        public static final Supplier<Boolean> PLANTER_BREAKS;
        public static final Supplier<Boolean> FD_PLANTER;
        public static final Supplier<Boolean> WAY_SIGN_ENABLED;
        public static final Supplier<Boolean> ROAD_SIGN_DISTANCE_TEXT;
        public static final Supplier<Boolean> ROAD_SIGN_ENABLED;
        public static final Supplier<Integer> ROAD_SIGN_MAX_SEARCH_RADIUS;
        public static final Supplier<Integer> ROAD_SIGN_MAX_SEARCHES;
        public static final Supplier<Boolean> ROAD_SIGN_EXIT_EARLY;
        public static final Supplier<Boolean> GLOBE_ENABLED;
        public static final Supplier<Boolean> GLOBE_COORDINATES;
        public static final Supplier<Boolean> GLOBE_SEPIA;
        public static final Supplier<Boolean> PEDESTAL_ENABLED;
        public static final Supplier<Double> CRYSTAL_ENCHANTING;
        public static final Supplier<Boolean> TIMBER_FRAME_ENABLED;
        public static final Supplier<Boolean> REPLACE_DAUB;
        public static final Supplier<Boolean> SWAP_TIMBER_FRAME;
        public static final Supplier<Boolean> AXE_TIMBER_FRAME_STRIP;
        public static final Supplier<Boolean> DAUB_ENABLED;
        public static final Supplier<Boolean> WATTLE_AND_DAUB_ENABLED;
        public static final Supplier<Boolean> ASH_BRICKS_ENABLED;
        public static final Supplier<Boolean> GRAVEL_BRICKS_ENABLED;
        public static final Supplier<Boolean> GRAVEL_BRICKS_BREAKING;
        public static final Supplier<Boolean> SLIDY_BLOCK_ENABLED;
        public static final Supplier<Double> SLIDY_BLOCK_SPEED;
        public static final Supplier<Boolean> BUNTINGS_ENABLED;
        public static final Supplier<Boolean> SCONCE_ENABLED;
        public static final Supplier<Boolean> SCONCE_LEVER_ENABLED;
        public static final Supplier<Boolean> STONE_LAMP_ENABLED;
        public static final Supplier<Boolean> END_STONE_LAMP_ENABLED;
        public static final Supplier<Boolean> REDSTONE_LANTERN_ENABLED;
        public static final Supplier<Boolean> BLACKSTONE_LAMP_ENABLED;
        public static final Supplier<Boolean> DEEPSLATE_LAMP_ENABLED;
        public static final Supplier<Boolean> CHECKERBOARD_ENABLED;
        public static final Supplier<Boolean> NETHERITE_TRAPDOOR_ENABLED;
        public static final Supplier<Boolean> NETHERITE_DOOR_ENABLED;
        public static final Supplier<Boolean> NETHERITE_DOOR_UNBREAKABLE;
        public static final Supplier<Boolean> PANCAKES_ENABLED;
        public static final Supplier<Boolean> TILE_ENABLED;
        public static final Supplier<Boolean> RAKED_GRAVEL_ENABLED;
        public static final Supplier<Boolean> STATUE_ENABLED;
        public static final Supplier<Boolean> FEATHER_BLOCK_ENABLED;
        public static final Supplier<Boolean> FLINT_BLOCK_ENABLED;
        public static final Supplier<Boolean> FINE_WOOD_ENABLED;
        public static final Supplier<Boolean> DOORMAT_ENABLED;
        public static final Supplier<Boolean> FLOWER_BOX_ENABLED;
        public static final Supplier<Boolean> FLOWER_BOX_SIMPLE_MODE;
        public static final Supplier<Boolean> BLACKSTONE_TILE_ENABLED;
        public static final Supplier<Boolean> LAPIS_BRICKS_ENABLED;
        //public static final Supplier<Boolean> BRITTLESTONE_ENABLED;
        //public static final Supplier<Boolean> BRITTLESTONE_BRICKS_ENABLED;
        public static final Supplier<Boolean> CANDLE_HOLDER_ENABLED;
        public static final Supplier<Boolean> FIRE_PIT_ENABLED;
        public static final Supplier<Boolean> WICKER_FENCE_ENABLED;
        public static final Supplier<Boolean> PIGNATA_ENABLED;
        public static final Supplier<Integer> PIGNATA_HEAL_INTERVAL;
        public static final Supplier<Boolean> AWNING_ENABLED;
        public static final Supplier<Boolean> AWNING_SLANT;
        public static final Supplier<Boolean> AWNING_FALL_THROUGH;
        public static final Supplier<Double> AWNINGS_BOUNCE_ANGLE;
        public static final Supplier<Boolean> HAT_STAND_ENABLED;
        public static final Supplier<Boolean> HAT_STAND_UNRESTRICTED;

        static {
            ConfigBuilder builder = builderReference.get();

            builder.icon("minecraft:oxidized_copper").push("building");

            builder.push("spider_head");
            SPIDER_HEAD_ENABLED = builder.mainFeature();
            builder.pop();

            builder.push(ModConstants.BARNACLES_NAME);
            BARNACLES_ENABLED = builder.mainFeature();
            builder.pop();

            builder.push("blackboard");
            BLACKBOARD_ENABLED = builder.mainFeature();
            BLACKBOARD_COLOR = builder.comment("Enable to draw directly on a blackboard using any dye. Gui still only works in black and white")
                    .define("colored_blackboard", PlatHelper.isModLoaded("chalk"));
            BLACKBOARD_MODE = builder.comment("Interaction mode for blackboards")
                    .define("interaction_mode", BlackboardBlock.UseMode.BOTH);
            BLACKBOARD_CONNECTED_GUI = builder.comment("Opening a blackboard gui also shows up to a 3x3 of connected blackboards so you can draw on all of them at once")
                    .define("connected_gui", true);
            builder.pop();


            builder.push(ModConstants.GRAVEL_BRICKS_NAME);
            GRAVEL_BRICKS_ENABLED = builder.mainFeature();
            GRAVEL_BRICKS_BREAKING = builder.comment("Allows gravel bricks to break when fallen upon or when an entity walks on them with enough falling speed")
                    .define("allow_breaking", true);
            builder.pop();


            builder.push("slidy_block");
            SLIDY_BLOCK_ENABLED = builder.mainFeature();
            SLIDY_BLOCK_SPEED = builder.comment("Slidy block speed")
                    .define("speed", 0.125D, 0, 1);
            builder.pop();

            builder.push("timber_frame");
            TIMBER_FRAME_ENABLED = builder.mainFeature();
            SWAP_TIMBER_FRAME = builder.comment("Allow placing a timber frame directly on a block by holding shift")
                    .define("swap_on_shift", false);
            AXE_TIMBER_FRAME_STRIP = builder.comment("Allows axes to remove a framed block leaving the contained block intact")
                    .define("axes_strip", true);
            REPLACE_DAUB = builder.comment("Replace a timber frame with wattle and daub block when daub is placed in it")
                    .define("replace_daub", true);
            builder.pop();

            builder.push("iron_gate");
            IRON_GATE_ENABLED = builder.mainFeature();
            DOUBLE_IRON_GATE = builder.comment("Allows two iron gates to be opened simultaneously when on top of the other")
                    .define("double_opening", true);
            CONSISTENT_GATE = builder.comment("Makes iron (ang gold) gates behave like their door counterpart so for example iron gates will only be openable by redstone")
                    .define("door-like_gates", false);
            builder.pop();

            builder.push("gold_bars");
            GOLD_BARS_ENABLED = builder.mainFeature();
            builder.pop();

            builder.push("item_shelf");
            ITEM_SHELF_ENABLED = builder.mainFeature();
            ITEM_SHELF_LADDER = builder.comment("Makes item shelves climbable")
                    .define("climbable_shelves", false);
            builder.pop();

            builder.push("sugar_cube");
            SUGAR_CUBE_ENABLED = builder.mainFeature();
            SUGAR_BLOCK_HORSE_SPEED_DURATION = builder.comment("Duration in seconts of speed effect garanted to horses that eat a sugar cube")
                    .define("horse_speed_duration", 10, 0, 1000);
            builder.pop();

            builder.push("planter");
            PLANTER_ENABLED = builder.mainFeature();
            PLANTER_BREAKS = builder.comment("Makes so saplings that grow in a planter will break it turning into rooted dirt")
                    .define("broken_by_sapling", false);
            FD_PLANTER = builder.comment("When Farmers Delight is on planter will also act like rich soil and use it in its recipe")
                    .define("rich_soil_planter", true);
            builder.pop();

            builder.push("notice_board");
            NOTICE_BOARD_ENABLED = builder.mainFeature();
            NOTICE_BOARDS_UNRESTRICTED = builder.comment("Allows notice boards to accept and display any item, not just maps and books")
                    .define("allow_any_item", false);
            NOTICE_BOARD_GUI = builder.comment("Enables a GUI for the block. Not needed as the block just holds one item which you can place by clicking on it")
                    .define("gui", true);
            builder.pop();

            builder.push("pedestal");
            PEDESTAL_ENABLED = builder.mainFeature();
            CRYSTAL_ENCHANTING = PlatHelper.getPlatform().isFabric() ? ZERO : builder.comment("If enabled end crystals placed on a pedestals will provide an enchantment power bonus equivalent to 3 bookshelves")
                                                                              .define("crystal_enchanting", 3, 0d, 100);
            builder.pop();

            builder.push("ash");
            ASH_ENABLED = builder.mainFeature();
            ASH_BURN_CHANCE = builder.comment("Burnable blocks will have a chance to create ash layers when burned. Greater this number the greater the chance will be")
                    .define("ash_from_fire_chance", 1d, 0, 1);
            ASH_FROM_MOBS = PlatHelper.getPlatform().isFabric() ? FALSE :
                    builder.comment("Burning mobs will drop ash when they die").feature("ash_from_burning_mobs");
            ASH_RAIN = builder.comment("Allows rain to wash away ash layers overtime")
                    .define("rain_wash_ash", true);
            BASALT_ASH_ENABLED = builder.comment("Use a datapack to tweak rarity")
                    .worldReload().feature("basalt_ash");
            builder.pop();

            builder.push("flag");
            FLAG_ENABLED = builder.mainFeature();
            FLAG_POLE = builder.comment("Allows right/left clicking on a stick to lower/raise a flag attached to it")
                    .define("stick_pole", true);
            FLAG_POLE_LENGTH = builder.comment("Maximum allowed pole length")
                    .define("pole_length", 16, 0, 256);
            builder.pop();

            builder.push("goblet");
            GOBLET_ENABLED = builder.mainFeature();
            GOBLET_DRINK = builder.comment("Allows drinking from goblets").define("allow_drinking", true);
            builder.pop();

            builder.push("globe");
            GLOBE_ENABLED = builder.mainFeature();
            GLOBE_COORDINATES = builder.comment("Displays current coordinates when using a globe").define("show_coordinates", true);
            builder.comment("Sepia globes are automatically disabled if 'antique_ink' feature is disabled");
            GLOBE_SEPIA = builder.dependsOn(Tools.ANTIQUE_INK_ENABLED).feature("sepia_globe");
            builder.pop();

            builder.push(ModConstants.WAY_SIGN_NAME);
            WAY_SIGN_ENABLED = builder.mainFeature();
            builder.push("road_signs");
            ROAD_SIGN_ENABLED = builder.worldReload().comment("Entirely disables them from spawning").mainFeature();
            ROAD_SIGN_DISTANCE_TEXT = builder.comment("With this option road signs will display the distance to the structure that they are pointing to")
                    .define("show_distance_text", true);
            ROAD_SIGN_MAX_SEARCH_RADIUS = builder.comment("Maximum distance in chunks that road signs will search for structures")
                    .define("max_search_radius", 200, 0, 1000);
            ROAD_SIGN_EXIT_EARLY = builder.comment("Speeds up way sign feature searching by making the search stop at the first found structure. This means that way signs won't point to the nearest structure anymore")
                    .define("exit_search_early", true);
            ROAD_SIGN_MAX_SEARCHES = builder.comment("Maximum number of structure types from the tag that road signs will attempt to look for every time. Decreasing might speed up search at the cost of making them not point to the nearest structure out of all. Also if made too low and in cases it were to pick a structure that only spawns very rarely, this would actually slow down the search instead of speeding it up")
                    .define("max_structures_searches", 12, 1, 100);
            builder.pop();

            builder.pop();

            builder.push("daub");
            DAUB_ENABLED = builder.mainFeature();
            WATTLE_AND_DAUB_ENABLED = builder.feature(ModConstants.WATTLE_AND_DAUB);
            builder.pop();

            builder.push("ash_bricks");
            ASH_BRICKS_ENABLED = builder.mainFeature();
            builder.pop();

            builder.push("hat_stand");
            HAT_STAND_ENABLED = builder.mainFeature();
            HAT_STAND_UNRESTRICTED = builder.comment("Allow all items to go on hat stand")
                    .define("unrestricted", false);
            builder.pop();

            builder.push(ModConstants.AWNING_NAME);
            AWNING_ENABLED = builder.mainFeature();
            AWNING_SLANT = builder.comment("Allows having slanted awnings. Disabled if you feel its cursed.")
                    .define("slant", true);
            AWNING_FALL_THROUGH = builder.comment("Allows entities to fall through awnings, when shifting.")
                    .define("shift_through", true);
            AWNINGS_BOUNCE_ANGLE = builder.comment("Bouncing angle of slanted awnings")
                    .define("angle", Math.toDegrees(Math.atan(16d / 6d)), 0.0, 90.0);

            builder.pop();

            builder.push(ModConstants.FLOWER_BOX_NAME);
            FLOWER_BOX_ENABLED = builder.mainFeature();
            FLOWER_BOX_SIMPLE_MODE = builder.comment("Makes so flower boxes can only contain one tall flower item per block")
                    .define("simple_mode", true);
            builder.pop();

            builder.push("netherite_doors");
            NETHERITE_DOOR_ENABLED = builder.feature("door");
            NETHERITE_TRAPDOOR_ENABLED = builder.feature("trapdoor");
            NETHERITE_DOOR_UNBREAKABLE = builder.comment("Makes netherite doors and trapdoors unbreakable")
                    .define("unbreakable", false);
            builder.pop();

            LAPIS_BRICKS_ENABLED = builder.feature(ModConstants.LAPIS_BRICKS_NAME);
            //BRITTLESTONE_ENABLED = builder.feature(ModConstants.BRITTLESTONE_NAME);
            //BRITTLESTONE_BRICKS_ENABLED = ()-> false;// builder.feature(ModConstants.BRITTLESTONE_BRICKS_NAME);
            DEEPSLATE_LAMP_ENABLED = builder.feature(ModConstants.DEEPSLATE_LAMP_NAME);
            END_STONE_LAMP_ENABLED = builder.feature(ModConstants.END_STONE_LAMP_NAME);
            REDSTONE_LANTERN_ENABLED = builder.feature(ModConstants.REDSTONE_LANTERN_NAME);
            BLACKSTONE_LAMP_ENABLED = builder.feature(ModConstants.BLACKSTONE_LAMP_NAME);
            STONE_LAMP_ENABLED = builder.feature(ModConstants.STONE_LAMP_NAME);
            TILE_ENABLED = builder.feature(ModConstants.STONE_TILE_NAME);
            BLACKSTONE_TILE_ENABLED = builder.feature(ModConstants.BLACKSTONE_TILE_NAME);
            builder.comment("Buntings are automatically disabled if 'rope' feature is disabled");
            BUNTINGS_ENABLED = builder.dependsOn(Functional.ROPE_ENABLED).feature(ModConstants.BUNTING_NAME);
            builder.push(ModConstants.SCONCE_NAME);
            SCONCE_ENABLED = builder.mainFeature();
            SCONCE_LEVER_ENABLED = builder.feature(ModConstants.SCONCE_LEVER_NAME);
            builder.pop();
            PANCAKES_ENABLED = builder.feature(ModConstants.PANCAKE_NAME);


            CHECKERBOARD_ENABLED = builder.feature(ModConstants.CHECKER_BLOCK_NAME);
            RAKED_GRAVEL_ENABLED = builder.feature(ModConstants.RAKED_GRAVEL_NAME);
            FEATHER_BLOCK_ENABLED = builder.feature(ModConstants.FEATHER_BLOCK_NAME);
            STATUE_ENABLED = builder.feature(ModConstants.STATUE_NAME);
            DOORMAT_ENABLED = builder.feature(ModConstants.DOORMAT_NAME);
            FLINT_BLOCK_ENABLED = builder.feature(ModConstants.FLINT_BLOCK_NAME);
            FINE_WOOD_ENABLED = builder.feature(ModConstants.FINE_WOOD_NAME);
            CANDLE_HOLDER_ENABLED = builder.feature(ModConstants.CANDLE_HOLDER_NAME);
            FIRE_PIT_ENABLED = builder.feature(ModConstants.FIRE_PIT_NAME);
            WICKER_FENCE_ENABLED = builder.feature(ModConstants.WICKER_FENCE_NAME);
            builder.push(ModConstants.PIGNATA_NAME);
            PIGNATA_ENABLED = builder.mainFeature();
            PIGNATA_HEAL_INTERVAL = builder.comment("Ticks a pignata takes to heal one heart of damage")
                    .define("heal_interval", 10, 1, 1000);
            builder.pop();
            //   SPEEDOMETER_ENABLED = builder.feature(ModConstants.SPEEDOMETER_NAME,ModConstants.SPEEDOMETER_NAME, false);

            builder.pop();
        }

        public static void init() {
        }

    }

    public static class Functional {

        public static final Supplier<Boolean> SAFE_ENABLED;
        public static final Supplier<Boolean> SAFE_UNBREAKABLE;
        public static final Supplier<Boolean> SAFE_SIMPLE;
        public static final Supplier<Boolean> BAMBOO_SPIKES_ENABLED;
        public static final Supplier<Boolean> TIPPED_SPIKES_ENABLED;
        public static final Supplier<Boolean> TIPPED_SPIKES_TAB;
        public static final Supplier<Boolean> ONLY_ALLOW_HARMFUL_INFINITE;
        public static final Supplier<Boolean> BAMBOO_SPIKES_DROP_LOOT;
        public static final Supplier<Boolean> SACK_ENABLED;
        public static final Supplier<Boolean> SACK_PENALTY;
        public static final Supplier<Integer> SACK_INCREMENT;
        public static final Supplier<Integer> SACK_SLOTS;
        public static final Supplier<Boolean> JAR_ENABLED;
        public static final Supplier<Integer> JAR_CAPACITY;
        public static final Supplier<Boolean> JAR_EAT;
        public static final Supplier<Boolean> JAR_CAPTURE;
        public static final Supplier<Boolean> JAR_COOKIES;
        public static final Supplier<Boolean> JAR_LIQUIDS;
        public static final Supplier<Boolean> JAR_ITEM_DRINK;
        public static final Supplier<Boolean> JAR_AUTO_DETECT;
        public static final Supplier<Boolean> CAGE_ENABLED;
        public static final Supplier<Boolean> CAGE_ALL_MOBS;
        public static final Supplier<Boolean> CAGE_ALL_BABIES;
        public static final Supplier<Boolean> CAGE_AUTO_DETECT;
        public static final Supplier<Boolean> CAGE_PERSISTENT_MOBS;
        public static final Supplier<Integer> CAGE_HEALTH_THRESHOLD;
        public static final Supplier<Boolean> CAGE_TAMED;
        public static final Supplier<Boolean> SOAP_ENABLED;
        public static final Supplier<Boolean> SOAP_BLOCK_CLEANING_ENABLED;
        public static final Supplier<List<String>> SOAP_DYE_CLEAN_BLACKLIST;
        public static final Supplier<Map<BlockPredicate, ResourceLocation>> SOAP_SPECIAL;
        public static final Supplier<Boolean> ROPE_ENABLED;
        public static final Supplier<ResourceLocation> ROPE_OVERRIDE;
        public static final Supplier<Boolean> ROPE_UNRESTRICTED;
        public static final Supplier<Boolean> ROPE_HORIZONTAL;
        public static final Supplier<ReplaceTableMode> ROPE_REPLACE_LOOT_TABLES;
        public static final Supplier<Boolean> ROPE_SLIDE;
        public static final Supplier<Boolean> ROPE_LEASH_KNOTS;
        public static final Supplier<Boolean> ROPE_ARROW_BREAK;
        public static final Supplier<Boolean> URN_ENABLED;
        public static final Supplier<Double> URN_ENTITY_SPAWN_CHANCE;
        public static final Supplier<Boolean> URN_PILE_ENABLED;
        public static final Supplier<Boolean> FLAX_ENABLED;
        public static final Supplier<Boolean> WILD_FLAX_ENABLED;
        public static final Supplier<Boolean> FODDER_ENABLED;
        public static final Supplier<Boolean> LUMISENE_ENABLED;
        public static final Supplier<Boolean> LUMISENE_BOTTLE;
        public static final Supplier<Integer> FLAMMABLE_DURATION;
        public static final Supplier<Integer> GLOWING_DURATION;
        public static final Supplier<Integer> FLAMMABLE_FROM_LUMISENE;
        public static final Supplier<Boolean> PRESENT_ENABLED;
        public static final Supplier<Boolean> TRAPPED_PRESENT_ENABLED;
        public static final Supplier<Boolean> HOURGLASS_ENABLED;
        public static final Supplier<Boolean> CANNON_ENABLED;
        public static final Supplier<Boolean> CANNON_BOAT_ENABLED;
        public static final Supplier<Double> CANNON_BOAT_RECOIL;
        public static final Supplier<TNTMode> CANNON_EXPLODE_TNT;
        public static final Supplier<Double> CANNON_FIRE_POWER;
        public static final Supplier<Integer> CANNON_FUSE_TIME;
        public static final Supplier<Integer> CANNON_COOLDOWN;
        public static final Supplier<Boolean> CANNONBALL_ENABLED;
        public static final Supplier<Double> CANNONBALL_RADIUS;
        public static final Supplier<Boolean> PLUNDERER_ENABLED;
        public static final Supplier<Boolean> GALLEONS_ENABLED;
        public static final Supplier<Boolean> NAVAL_RAID_WHEN_NO_LAND;
        public static final Supplier<Double> NAVAL_RAID_CHANCE;
        public static final Supplier<Integer> NAVAL_RAID_MIN_BOATS;
        public static final Supplier<Integer> NAVAL_RAID_MAX_BOATS;
        public static final Supplier<Double> CANNONBALL_POWER_SCALING;
        public static final Supplier<Boolean> PIRATE_DISC_ENABLED;

        static {
            ConfigBuilder builder = builderReference.get();

            builder.icon("minecraft:amethyst_shard").push("functional");

            builder.push("rope");
            ROPE_ENABLED = builder.comment("""
                    Also internally disables Galleons, Pulleys, Buntings, Rope arrows and rope mineshaft.
                    Also disables compat blocks such as supplementaries Farmers Delight rope tomatoes and Decorative blocks rope chandeliers.
                    Also reminder that you can disable any item from any mod with a recipe (datapack) + JEI hide""").mainFeature();

            ROPE_UNRESTRICTED = builder.comment("Allows ropes to be supported & attached to solid block sides")
                    .define("block_side_attachment", true);
            ROPE_SLIDE = builder.comment("Makes sliding down ropes as fast as free falling, still negating fall damage")
                    .define("slide_on_fall", true);
            ROPE_OVERRIDE = null;
            // builder.comment("In case you want to disable supplementaries ropes you can specify here another mod rope and they will be used for rope arrows and in mineshafts instead")
            // .define("rope_override", Supplementaries.res("rope"));
            ROPE_HORIZONTAL = builder.comment("Enables horizontal placement of ropes. Disabling will make ropes always non solid")
                    .define("horizontal_ropes", true);
            ROPE_LEASH_KNOTS = builder.comment("Leads can be tied to ropes")
                    .define("lead_knots", true);
            ROPE_ARROW_BREAK = builder.define("broken_by_arrows", true);
            ROPE_REPLACE_LOOT_TABLES = PlatHelper.getPlatform().isFabric() ? () -> ReplaceTableMode.NONE :
                    builder.comment("Use this config to turn allow supplementaries to replace all items tagged as #supplementaries:ropes with supplementaries own rope or turn them to air instead. This is applied to all loot tables (chests and drops)")
                    .define("replace_in_loot_tables", ReplaceTableMode.NONE);
            builder.pop();

            builder.push("jar");
            JAR_ENABLED = builder.mainFeature();
            JAR_CAPACITY = builder.comment("Jar liquid capacity: leave at 12 for pixel accuracy")
                    .define("capacity", 12, 0, 1024);
            JAR_EAT = builder.comment("Allow right click to instantly eat or drink food or potions inside a placed jar.\n" +
                            "Disable if you think this ability is op (honey for example). Cookies are excluded")
                    .define("drink_from_jar", false);
            JAR_ITEM_DRINK = builder.comment("Allows the player to directly drink from jar items")
                    .define("drink_from_jar_item", false);
            JAR_AUTO_DETECT = builder.comment("Dynamically allows all small mobs inside jars depending on their hitbox size")
                    .define("jar_auto_detect", false);
            JAR_CAPTURE = builder.comment("Allow Jars to capture small mobs")
                    .define("jar_capture", true);
            JAR_COOKIES = builder.comment("Allow Jars to hold cookies")
                    .define("jar_cookies", true);
            JAR_LIQUIDS = builder.comment("Allow Jars to hold liquids from bottles, buckets and bowls")
                    .define("jar_liquids", true);
            builder.pop();

            builder.push("cage");
            CAGE_ENABLED = builder.mainFeature();
            CAGE_ALL_MOBS = builder.comment("Allows all entities to be captured by cages and jars. Not meant for survival")
                    .define("allow_all_mobs", false);
            CAGE_ALL_BABIES = builder.comment("Allows all baby mobs to be captured by cages")
                    .define("cage_allow_all_babies", false);
            CAGE_AUTO_DETECT = builder.comment("Dynamically allows all small mobs inside cages depending on their hitbox size")
                    .define("cage_auto_detect", false);
            CAGE_PERSISTENT_MOBS = builder.comment("Makes it so all (hostile) mobs captured by cages and jars will be set to persistent so they won't despawn when released")
                    .define("persistent_mobs", false);
            CAGE_HEALTH_THRESHOLD = builder.comment("Health percentage under which mobs will be allowed to be captured by cages and jars. Leave at 100 to accept any health level")
                    .define("health_threshold", 100, 1, 100);
            CAGE_TAMED = builder.comment("When on, if a mob is tameable, it will only be capturable when tamed.")
                    .define("require_taming", true);
            builder.pop();

            builder.push("safe");
            SAFE_ENABLED = builder.mainFeature();
            SAFE_UNBREAKABLE = builder.comment("Makes safes only breakable by their owner or by a player in creative")
                    .define("prevent_breaking", false);
            SAFE_SIMPLE = builder.comment("Make safes simpler so they do not require keys:\n" +
                            "they will be bound to the first person that opens one and only that person will be able to interact with them")
                    .define("simple_safes", false);
            builder.pop();

            builder.push("sack");
            SACK_ENABLED = builder.mainFeature();
            SACK_PENALTY = builder.comment("Penalize the player with slowness effect when carrying too many sacks")
                    .define("sack_penalty", true);
            SACK_INCREMENT = builder.comment("Maximum number of sacks after which the overencumbered effect will be applied. Each multiple of this number will increase the effect strength by one")
                    .define("sack_increment", 2, 1, 50);
            SACK_SLOTS = builder.comment("How many slots should a sack have")
                    .define("slots", 9, 1, 27);
            builder.pop();

            builder.push("bamboo_spikes");

            BAMBOO_SPIKES_ENABLED = builder.mainFeature();
            TIPPED_SPIKES_ENABLED = builder.feature("tipped_spikes");
            BAMBOO_SPIKES_DROP_LOOT = builder.comment("Allows entities killed by spikes to drop loot as if they were killed by a player")
                    .define("player_loot", false);
            ONLY_ALLOW_HARMFUL_INFINITE = builder.comment("Alternative mode for bamboo spikes. Allows only harmful effects to be applied on them and they obtain infinite durability")
                    .define("only_allow_harmful_effects", true);
            TIPPED_SPIKES_TAB = builder.comment("Populate the creative inventory with all tipped spikes variations")
                    .define("populate_creative_tab", true);
            builder.pop();

            builder.push("urn");
            URN_ENABLED = builder.mainFeature();
            URN_ENTITY_SPAWN_CHANCE = builder.comment("Chance for an urn to spawn a critter from the urn_spawn tag")
                    .define("critter_spawn_chance", 0.01d, 0, 1);
            URN_PILE_ENABLED = builder.worldReload().feature("cave_urns");
            builder.pop();

            builder.push("soap");
            SOAP_ENABLED = builder.mainFeature();
            SOAP_BLOCK_CLEANING_ENABLED = builder.comment("Allows soap to clean blocks in-world. Disable to prevent in-world block cleaning while keeping soap item and recipes functional")
                    .define("block_cleaning_enabled", true);
            SOAP_DYE_CLEAN_BLACKLIST = builder.comment("Dyed Bock/Item types that cannot be cleaned with soap")
                    .define("clean_blacklist", List.of("minecraft:glazed_terracotta", "botania:mystical_flower",
                            "mna:chimerite_crystal", "botania:floating_flower", "minecraft:mushroom", "botania:mushroom",
                            "botania:tall_mystical_flower", "botania:petal_block", "morered:network_cable",
                            "xycraft_world:glowing_shiny_aurey_block", "xycraft_world:shiny_aurey_block", "xycraft_world:rgb_lamp",
                            "xycraft_world:glowing_rgb_viewer", "xycraft_world:glowing_matte_rgb_block", "xycraft_world:rgb_lamp_pole"));
            SOAP_SPECIAL = builder.comment("This is a map of special blocks that can be cleaned with soap. For items you will also need to add a recipe")
                    .defineObject("special_blocks", () -> Map.of(
                                    BlockPredicate.create("quark:dirty_glass"), ResourceLocation.withDefaultNamespace("glass"),
                                    BlockPredicate.create("quark:dirty_glass_pane"), ResourceLocation.withDefaultNamespace("glass_pane"),
                                    BlockPredicate.create("#alexscaves:cave_paintings"), ResourceLocation.parse("alexscaves:smooth_limestone")
                            ),
                            Codec.unboundedMap(BlockPredicate.CODEC, ResourceLocation.CODEC));
            builder.pop();

            builder.push("cannon");
            CANNON_ENABLED = builder.mainFeature();
            CANNON_EXPLODE_TNT = builder.comment("Makes TNT-like block shot from a cannon explode on impact")
                    .define("explode_tnt", TNTMode.IGNITE);
            CANNON_FIRE_POWER = builder.comment("Cannon fire power multiplier")
                    .define("fire_power", 0.6d, 0, 5);
            CANNON_FUSE_TIME = builder.comment("Time for a cannon to fire a projectile after it has been lit up")
                    .define("fuse_time", 40, 0, 500);
            CANNON_COOLDOWN = builder.comment("Time for a cannon to be able to fire again after it has been fired")
                    .define("cooldown", 60, 0, 500);
            builder.push(ModConstants.CANNON_BOAT_NAME);
            CANNON_BOAT_ENABLED = builder.mainFeature();
            CANNON_BOAT_RECOIL = builder.comment("Cannon boat recoil multiplier. Higher values will make the cannon boat recoil more when firing a cannonball")
                    .define("recoil_multiplier", 0.5d, 0, 5);
            builder.pop();
            builder.push("cannonball");
            CANNONBALL_ENABLED = builder.mainFeature();
            CANNONBALL_POWER_SCALING = builder.comment("Cannonball power scaling. Higher values will make cannonballs have more energy. Reminder that the damage and breaking power of a cannonball is proportional to its energy (speed squared) times this constant")
                    .define("power_scaling", 3.5, 0, 100);
            CANNONBALL_RADIUS = builder.comment("Radius of the 'explosion' when a cannonball hits a block. Set to 0 to disable")
                    .define("break_radius", 1.1, 0, 10);
            builder.pop();


            builder.push("plunderer");
            PLUNDERER_ENABLED = builder.mainFeature();
            builder.comment("Galleons are automatically disabled if 'rope' feature is disabled");
            GALLEONS_ENABLED = builder.dependsOn(ROPE_ENABLED).feature(ModConstants.GALLEON_NAME);
            NAVAL_RAID_WHEN_NO_LAND = builder.comment("When a raid finds no land to spawn a wave on (village surrounded by water) vanilla just cancels it. With this on the whole wave spawns on open water instead, riding boats steered by plunderers")
                    .define("naval_raid_when_no_land", true);
            NAVAL_RAID_CHANCE = builder.comment("Chance for some of a raid wave pillagers to arrive on boats from open water near the village instead of on land. Each boat carries a plunderer at the helm, which takes the place of one of the wave pillagers, and one more pillager. Raid size is unchanged. Set to 0 to disable")
                    .define("naval_raid_chance", 0.4, 0, 1);
            NAVAL_RAID_MIN_BOATS = builder.comment("Boats on the first wave")
                    .define("naval_raid_min_boats", 1, 0, 8);
            NAVAL_RAID_MAX_BOATS = builder.comment("Boats on the last wave. Waves in between scale linearly. Never more than the wave has pillagers to fill them")
                    .define("naval_raid_max_boats", 2, 0, 8);
            builder.pop();

            PIRATE_DISC_ENABLED = builder.feature(ModConstants.PIRATE_DISC_NAME);
            builder.pop();

            builder.push("present");
            PRESENT_ENABLED = builder.mainFeature();
            TRAPPED_PRESENT_ENABLED = builder.feature(ModConstants.TRAPPED_PRESENT_NAME);
            builder.pop();

            builder.push("flax");
            FLAX_ENABLED = builder.mainFeature();
            WILD_FLAX_ENABLED = builder.worldReload().feature("wild_flax");
            builder.pop();

            LUMISENE_ENABLED = builder
                    .icon(ModConstants.LUMISENE_BUCKET_NAME)
                    .pushFeature(ModConstants.LUMISENE_NAME);

            builder.push(ModConstants.LUMISENE_BOTTLE_NAME);
            LUMISENE_BOTTLE = builder
                    .comment("Enables lumisene bottles and the flammable effect and lumisene bottles. Turn off if you think its over the top and doesnt match with existing effects")
                    .mainFeature();
            FLAMMABLE_DURATION = builder.comment("Duration of the flammable effect when you drink a lumisene bottle")
                    .gameRestart()
                    .define("flammable_duration", 300, 0, 10000);
            GLOWING_DURATION = builder.comment("Duration of the glowing effect when you drink a lumisene bottle")
                    .gameRestart()
                    .define("glowing_duration", 200, 0, 10000);
            builder.pop();
            FLAMMABLE_FROM_LUMISENE = builder.comment("Gives the flammable effext also when merely stepping on lumisene. Turning this off if you think effects are not something that should be applied like that and just by drinking it.")
                    .define("flammable_from_lumisene_block_duration", 50, 0, 10000);
            builder.pop();

            FODDER_ENABLED = builder.feature(ModConstants.FODDER_NAME);
            HOURGLASS_ENABLED = builder.feature(ModConstants.HOURGLASS_NAME);

            builder.pop();
        }

        public static void init() {
        }
    }

    public static class Tools {
        public static final Supplier<Boolean> BUBBLE_BLOWER_ENABLED;
        public static final Supplier<Integer> BUBBLE_BLOWER_COST;
        public static final Supplier<Integer> BUBBLE_LIFETIME;
        public static final Supplier<Integer> BUBBLE_BLOWER_MAX_CHARGES;
        public static final Supplier<Boolean> BUBBLE_BREAK;
        public static final Supplier<Boolean> QUIVER_ENABLED;
        public static final Supplier<Boolean> QUIVER_PREVENTS_SLOWS;
        public static final Supplier<Integer> QUIVER_SLOTS;
        public static final Supplier<Double> QUIVER_SKELETON_SPAWN;
        public static final Supplier<Boolean> QUIVER_DEPEND_ON_GLOBAL_DIFFICULTY;
        public static final Supplier<Boolean> QUIVER_CURIO_ONLY;
        public static final Supplier<Boolean> QUIVER_PICKUP;
        public static final Supplier<Boolean> LUNCH_BOX_ENABLED;
        public static final Supplier<Boolean> LUNCH_BOX_PLACEABLE;
        public static final Supplier<Integer> LUNCH_BOX_SLOTS;
        public static final Supplier<Boolean> WRENCH_ENABLED;
        public static final Supplier<CommonConfigs.Hands> WRENCH_BYPASS;
        public static final Supplier<Boolean> SLINGSHOT_ENABLED;
        public static final Supplier<Double> SLINGSHOT_RANGE;
        public static final Supplier<Integer> SLINGSHOT_CHARGE;
        public static final Supplier<Double> SLINGSHOT_DECELERATION;
        public static final Supplier<Boolean> UNRESTRICTED_SLINGSHOT;
        public static final Supplier<Boolean> SLINGSHOT_POTIONS;
        public static final Supplier<Boolean> SLINGSHOT_BUCKETS;
        public static final Supplier<Double> SLINGSHOT_DAMAGEABLE_DAMAGE;
        public static final Supplier<Boolean> SLINGSHOT_BOMBS;
        public static final Supplier<Boolean> SLINGSHOT_FIRECHARGE;
        public static final Supplier<Boolean> SLINGSHOT_SNOWBALL;
        public static final Supplier<Boolean> SLINGSHOT_ENDERPEARLS;
        public static final Supplier<Boolean> BOMB_ENABLED;
        public static final Supplier<Double> BOMB_RADIUS;
        public static final Supplier<Integer> BOMB_FUSE;
        public static final Supplier<Boolean> BOMB_COOLDOWN;
        public static final Supplier<BombEntity.BreakingMode> BOMB_BREAKS;
        public static final Supplier<Double> BOMB_BLUE_RADIUS;
        public static final Supplier<BombEntity.BreakingMode> BOMB_BLUE_BREAKS;
        public static final Supplier<Integer> BOMB_BLUE_SPLIT_COUNT;
        public static final Supplier<Double> BOMB_BLUE_BABY_RADIUS;
        public static final Supplier<Integer> BOMB_BLUE_BABY_FIRE;
        public static final Supplier<Boolean> FLUTE_ENABLED;
        public static final Supplier<Boolean> FLUTE_UNBOUND;
        public static final Supplier<Integer> FLUTE_RADIUS;
        public static final Supplier<Integer> FLUTE_DISTANCE;
        public static final Supplier<Boolean> ROPE_ARROW_ENABLED;
        public static final Supplier<Integer> ROPE_ARROW_CAPACITY;
        public static final Supplier<Boolean> ROPE_ARROW_CROSSBOW;
        public static final Supplier<Boolean> ANTIQUE_INK_ENABLED;
        //        public static final Supplier<Boolean> ORICHALCUM_ENABLED;
        public static final Supplier<Boolean> CANDY_ENABLED;
        public static final Supplier<Boolean> STASIS_ENABLED;
        public static final Supplier<Boolean> WHIMSY_ENABLED;
        public static final Supplier<Boolean> CAROUSEL_ENABLED;
        public static final Supplier<Boolean> DEPTH_METER_ENABLED;
        public static final Supplier<Boolean> POPPER_ENABLED;
        public static final Supplier<Boolean> SLICE_MAP_ENABLED;
        public static final Supplier<Double> SLICE_MAP_RANGE;

        static {
            ConfigBuilder builder = builderReference.get();

            builder.icon("minecraft:golden_pickaxe").push("tools");

            builder.push("quiver");
            QUIVER_ENABLED = builder.mainFeature();
            QUIVER_PREVENTS_SLOWS = builder.comment("Allows using a quiver without being slowed down")
                    .define("use_without_slow", true);
            QUIVER_SLOTS = builder.comment("Arrow stacks that can fit inside a quiver. Requires reboot")
                    .gameRestart()
                    .define("slots", 6, 1, 9);
            QUIVER_SKELETON_SPAWN = builder.comment("Increase this number to alter the probability for a Skeleton with quiver to spawn. Note that this also depends on local difficulty so you wont ever see them on easy and very rarely on normal. Similar logic to equipment")
                    .define("quiver_skeleton_spawn_chance", 0.03d, 0, 1);
            QUIVER_DEPEND_ON_GLOBAL_DIFFICULTY = builder.comment("If enabled, the quiver skeleton spawn chance will depend on the local difficulty of the world. If disabled, it will always be the same")
                    .define("quiver_skeleton_spawn_depend_on_global_difficulty", true);
            QUIVER_CURIO_ONLY = builder.comment("Allows quiver to only be used when in offhand or in curio invSlot")
                    .define("only_works_in_curio", false);
            QUIVER_PICKUP = builder.comment("Arrows you pickup will try to go in a quiver if available provided it has some arrow of the same explosionType")
                    .define("quiver_pickup", true);
            builder.pop();

            builder.push("lunch_basket");
            LUNCH_BOX_ENABLED = builder.mainFeature();
            LUNCH_BOX_PLACEABLE = builder.comment("Allows lunch baskets to be placed on the ground")
                    .define("placeable", true);
            LUNCH_BOX_SLOTS = builder.comment("Arrow stacks that can fit inside a lunch basket. Requires reboot")
                    .gameRestart()
                    .define("slots", 6, 1, 9);
            builder.pop();

            builder.push("slice_map");
            SLICE_MAP_ENABLED = builder.mainFeature();
            SLICE_MAP_RANGE = builder.comment("Multiplier that will be applied by slice maps to lower their range compared to normal maps")
                    .define("range_multiplier", 0.25, 0, 1);
            builder.pop();

            builder.push("bubble_blower");
            BUBBLE_BLOWER_ENABLED = builder.mainFeature();
            BUBBLE_BLOWER_COST = builder.comment("Amount of soap consumed per bubble block placed")
                    .define("stasis_cost", 5, 1, 25);
            builder.push("bubble_block");
            BUBBLE_LIFETIME = builder.comment("Max lifetime of bubble blocks. Set to 10000 to have it infinite")
                    .define("lifetime", 20 * 60, 1, 10000);
            BUBBLE_BREAK = builder.comment("Can bubble break when touched on?")
                    .define("break_when_touched", true);
            BUBBLE_BLOWER_MAX_CHARGES = builder.comment("Max number of charges a bubble blower can hold")
                    .gameRestart()
                    .define("max_charges", 200, 1, 1000000);
            builder.pop();

            builder.pop();

            builder.push("wrench");
            WRENCH_ENABLED = builder.mainFeature();
            WRENCH_BYPASS = builder.comment("Allows wrenches to bypass a block interaction action prioritizing their own when on said hand")
                    .define("bypass_when_on", CommonConfigs.Hands.MAIN_HAND);
            builder.pop();

            //rope arrow
            builder.push("rope_arrow");
            builder.comment("Rope arrows are automatically disabled if 'rope' feature is disabled");
            ROPE_ARROW_ENABLED = builder.dependsOn(Functional.ROPE_ENABLED).mainFeature();
            ROPE_ARROW_CAPACITY = builder.comment("Max number of rope items allowed to be stored inside a rope arrow")
                    .gameRestart()
                    .define("capacity", 32, 1, 256);
            ROPE_ARROW_CROSSBOW = builder.comment("Makes rope arrows exclusive to crossbows")
                    .define("exclusive_to_crossbows", false);
            builder.pop();
            //flute
            builder.push("flute");
            FLUTE_ENABLED = builder.mainFeature();
            FLUTE_UNBOUND = builder.comment("Allows flute to be unbound. Unbound flutes will search for pets in a radius and teleport them to the player")
                    .define("unbound", false);
            FLUTE_RADIUS = builder.comment("Radius in which an unbound flute will search pets")
                    .define("unbound_radius", 64, 0, 500);
            FLUTE_DISTANCE = builder.comment("Max distance at which a bound flute will allow a pet to teleport")
                    .define("bound_distance", 64, 0, 500);

            builder.pop();

            builder.push("bomb");
            BOMB_ENABLED = builder.mainFeature();
            BOMB_RADIUS = builder.comment("Bomb explosion radius (damage depends on this)")
                    .define("explosion_radius", 2, 0.1, 10);
            BOMB_BREAKS = builder.comment("Do bombs break blocks like tnt?")
                    .define("break_blocks", BombEntity.BreakingMode.WEAK);
            BOMB_FUSE = builder.comment("Put here any number other than 0 to have your bombs explode after a certain amount of ticks instead than on contact")
                    .define("bomb_fuse", 0, 0, 100000);
            BOMB_COOLDOWN = builder.comment("Enable bomb item cooldown")
                    .define("cooldown", true);
            builder.push("blue_bomb");
            BOMB_BLUE_RADIUS = builder.comment("Blue bomb explosion radius. Same blast as a normal bomb, just a bit bigger")
                    .define("explosion_radius", 3d, 0.1, 10);
            BOMB_BLUE_BREAKS = builder.comment("Do blue bombs break blocks like tnt?")
                    .define("break_blocks", BombEntity.BreakingMode.WEAK);
            BOMB_BLUE_SPLIT_COUNT = builder.comment("How many baby bombs a blue bomb scatters when it goes off. Set to 0 to turn it into a plain, bigger bomb")
                    .define("split_count", 5, 0, 32);
            BOMB_BLUE_BABY_RADIUS = builder.comment("Explosion radius of the baby bombs scattered by a blue bomb")
                    .define("baby_explosion_radius", 1.2, 0.1, 10);
            BOMB_BLUE_BABY_FIRE = builder.comment("Seconds of fire baby bombs set nearby entities on fire for. 0 to disable")
                    .define("baby_fire_duration", 5, 0, 100);
            builder.pop();
            builder.pop();

            builder.push("slingshot");
            SLINGSHOT_ENABLED = builder.mainFeature();
            SLINGSHOT_RANGE = builder.comment("Slingshot range multiplier. Affect the initial projectile speed")
                    .define("range_multiplier", 1d, 0, 5);
            SLINGSHOT_CHARGE = builder.comment("Time in ticks to fully charge a slingshot")
                    .define("charge_time", 20, 0, 100);
            SLINGSHOT_DECELERATION = builder.comment("Deceleration for the stasis projectile")
                    .define("stasis_deceleration", 0.9625, 0.1, 1);
            UNRESTRICTED_SLINGSHOT = builder.comment("Allow enderman to intercept any slingshot projectile")
                    .define("unrestricted_enderman_intercept", true);
            SLINGSHOT_BUCKETS = builder.comment("Allows buckets to be thrown by slingshots. Thrown buckets will place their content when they land")
                    .define("allow_buckets", true
                    );
            SLINGSHOT_DAMAGEABLE_DAMAGE = builder.comment("Damage that items in the 'supplementaries:slingshot_damageable' tag will deal. Scales with thrown speed. Tag is empty by default.")
                    .define("damageable_damage", 0.5, 0, 100);

            //TODO: fix these
            SLINGSHOT_POTIONS = builder.comment("Allows splash potions to be thrown by slingshots")
                    .define("allow_splash_potions", false);
            SLINGSHOT_BOMBS = builder.comment("Allows bombs to be thrown by slingshots")
                    .define("allow_bombs", false);
            SLINGSHOT_FIRECHARGE = builder.comment("Allows fire charges to be thrown by slingshots")
                    .define("allow_fire_charges", false);
            SLINGSHOT_SNOWBALL = builder.comment("Allows snowballs to be thrown by slingshots")
                    .define("allow_snowballs", false);
            SLINGSHOT_ENDERPEARLS = builder.comment("Allows enderpearls to be thrown by slingshots")
                    .define("allow_enderpearls", false);
            builder.pop();

            builder.push("antique_ink");
            ANTIQUE_INK_ENABLED = builder.mainFeature();
            builder.pop();

//            builder.push("orichalcum");
//            ORICHALCUM_ENABLED = builder.mainFeature();
//            builder.pop();
            CANDY_ENABLED = builder.feature(ModConstants.CANDY_NAME);

            builder.push("enchantments");
            STASIS_ENABLED = builder.comment("Slingshot projectiles ignore gravity")
                    .feature(ModConstants.STASIS_NAME);
            WHIMSY_ENABLED = builder.comment("Quivers and lunch baskets pick a random slot")
                    .feature(ModConstants.WHIMSY_NAME);
            CAROUSEL_ENABLED = builder.comment("Quivers and lunch baskets cycle to the next slot")
                    .feature(ModConstants.CAROUSEL_NAME);
            builder.pop();

            DEPTH_METER_ENABLED = builder.feature(ModConstants.DEPTH_METER_NAME);
            POPPER_ENABLED = builder.feature(ModConstants.CONFETTI_POPPER_NAME);

            builder.pop();
        }

        public static void init() {
        }
    }

    public static class Tweaks {
        public static final Supplier<Boolean> USE_CANNON_BOAT;
        public static final Supplier<Boolean> DISMOUNT_BOAT;
        public static final Supplier<Boolean> DRAGON_PATTERN;
        public static final Supplier<Boolean> APPLE_DISENCHANT;
        public static final Supplier<Boolean> ENDER_PEAR_DISPENSERS;
        public static final Supplier<Boolean> BUNDLE_DISPENSER;
        public static final Supplier<Boolean> AXE_DISPENSER_BEHAVIORS;
        public static final Supplier<Boolean> THROWABLE_BRICKS_ENABLED;
        public static final Supplier<Boolean> PLACEABLE_STICKS;
        public static final Supplier<Boolean> PLACEABLE_RODS;
        public static final Supplier<Boolean> RAKED_GRAVEL;
        public static final Supplier<Boolean> BOTTLE_XP;
        public static final Supplier<Integer> BOTTLING_COST;
        public static final Supplier<String> BOTTLING_TARGET;
        public static final Supplier<Boolean> RANDOM_ADVENTURER_MAPS;
        public static final Supplier<Integer> RANDOM_ADVENTURER_MAPS_MAX_SEARCHES;
        public static final Supplier<Integer> RANDOM_ADVENTURER_MAX_SEARCH_RADIUS;
        public static final Supplier<Boolean> MAP_MARKERS;
        public static final Supplier<DeathMarkerMode> DEATH_MARKER;
        public static final Supplier<Boolean> QUARK_QUILL;
        public static final Supplier<Integer> QUILL_MIN_SEARCH_RADIUS;
        public static final Supplier<Boolean> REPLACE_VANILLA_MAPS;
        public static final Supplier<Boolean> TINTED_MAP;
        public static final Supplier<Boolean> PLACEABLE_BOOKS;
        public static final Supplier<Boolean> ZOMBIE_HORSE_CONVERSION;
        public static final Supplier<Boolean> ZOMBIE_HORSE;
        public static final Supplier<Integer> ZOMBIE_HORSE_COST;
        public static final Supplier<Boolean> ZOMBIE_HORSE_UNDERWATER;
        public static final Supplier<Boolean> PLACEABLE_GUNPOWDER;
        public static final Supplier<Integer> GUNPOWDER_BURN_SPEED;
        public static final Supplier<Integer> GUNPOWDER_SPREAD_AGE;
        public static final Supplier<Boolean> MIXED_BOOKS;
        public static final Supplier<Boolean> WANDERING_TRADER_DOORS;
        public static final Supplier<Boolean> SCARE_VILLAGERS;
        public static final Supplier<Boolean> BAD_LUCK_CAT;
        public static final Supplier<Boolean> BAD_LUCK_LIGHTNING;
        public static final Supplier<Boolean> ITEM_LORE;
        public static final Supplier<Boolean> SUS_RECIPES;
        public static final Supplier<Boolean> SLIMED_EFFECT;
        public static final Supplier<Boolean> THROWABLE_SLIMEBALLS;
        public static final Supplier<Boolean> CLOCK_CLICK;
        public static final Supplier<Boolean> COMPASS_CLICK;
        public static final Supplier<Boolean> COMPASS_WORKS_IN_UNNATURAL_DIMENSIONS;
        public static final Supplier<SlimedJumpMode> HINDERS_JUMP;
        public static final Supplier<Double> SLIMED_PER_SIZE;
        public static final Supplier<Integer> SLIME_DURATION;
        public static final Supplier<Boolean> MUD_BALL_SLIMED;
        public static final Supplier<Integer> MUD_BALL_DURATION;
        public static final Supplier<Boolean> PUSH_BLOCK_ENTITIES;
        public static final Supplier<Boolean> COOPERATIVE_PISTONS;
        public static final Supplier<Boolean> MOVED_CAULDRON_FILLING;

        static {
            ConfigBuilder builder = builderReference.get();

            builder.comment("Vanilla tweaks").icon("wrench").push("tweaks");

            DRAGON_PATTERN = builder.comment("Adds dragon banner pattern made from dragon head")
                    .feature(ModConstants.DRAGON_PATTERN_NAME);

            builder.push("ai_tweaks");
            USE_CANNON_BOAT = builder.comment("Allows pillagers to use cannon boats. Add more entities to the 'supplementaries:can_use_cannon_boats' tag to allow them to use cannon boats as well")
                    .define("pillagers_use_cannon_boats", true);
            DISMOUNT_BOAT = builder.comment("Allows mobs (like raiders and endermen) to dismount from boats when on land. Add more entities to the 'supplementaries:can_dismount_boats' tag to allow them to dismount as well")
                    .define("smart_boat_dismount", true);
            WANDERING_TRADER_DOORS = builder.comment("Allows traders to open doors (because they couldn't apparently)")
                    .define("traders_open_doors", true);
            SCARE_VILLAGERS = builder.comment("Noteblocks with a zombie head will scare off villagers")
                    .define("noteblock_scare", true);
            builder.pop();

            APPLE_DISENCHANT = builder.icon("minecraft:enchanted_golden_apple")
                    .feature("golden_apple_disenchant");

            builder.icon("minecraft:dispenser").push("dispenser_tweaks");
            AXE_DISPENSER_BEHAVIORS = builder.comment("Allows dispensers to use axes on blocks to strip logs and scrape off copper oxidation and wax")
                    .define("axe_strip", true);
            ENDER_PEAR_DISPENSERS = builder.comment("Enables shooting ender pearls with dispensers")
                    .define("shoot_ender_pearls", true);
            BUNDLE_DISPENSER = builder.comment("Enables extracting bundles items with dispensers")
                    .define("extract_from_bundles", true);
            builder.pop();

            //throwable bricks
            builder.icon("minecraft:brick").push("throwable_bricks");
            THROWABLE_BRICKS_ENABLED = builder.comment("Throw bricks at your foes! Might break glass blocks")
                    .define("enabled", true);
            builder.pop();

            builder.icon("minecraft:stick").push("placeable_sticks");
            PLACEABLE_STICKS = builder.comment("Allow placeable sticks")
                    .icon("minecraft:stick")
                    .feature("sticks");
            PLACEABLE_RODS = builder.comment("Allow placeable blaze and breeze rods")
                    .icon("minecraft:blaze_rod")
                    .feature("blaze_rods");
            builder.pop();

            PLACEABLE_GUNPOWDER = builder.icon("minecraft:gunpowder")
                    .comment("Allow placeable gunpowder")
                    .pushFeature("placeable_gunpowder");
            GUNPOWDER_BURN_SPEED = builder.comment("Number of ticks it takes for gunpowder to burn 1 stage (out of 8). Increase to slow it down")
                    .define("speed", 2, 0, 20);
            GUNPOWDER_SPREAD_AGE = builder.comment("Age at which it spread to the next gunpowder block. Also affects speed")
                    .define("spread_age", 2, 0, 8);
            builder.pop();

            RAKED_GRAVEL = builder.comment("allow gravel to be raked with a hoe")
                    .feature("raked_gravel");

            builder.icon("minecraft:experience_bottle").push("bottle_xp");
            BOTTLE_XP = builder.comment("Allow bottling up xp by using a bottle on an enchanting table")
                    .define("enabled", false);
            BOTTLING_COST = builder.comment("bottling health cost")
                    .define("cost", 2, 0, 20);
            BOTTLING_TARGET = builder.comment("Block that should be clicked on for bottling to work. Leave blank for enchanting table. You can put another block here from another mod if you find it more fitting")
                    .define("target_block", "");
            builder.pop();

            builder.icon("minecraft:filled_map").push("map_tweaks");
            builder.push("random_adventurer_maps");
            RANDOM_ADVENTURER_MAPS = builder.comment("Cartographers will sell 'adventurer maps' that will lead to a random vanilla structure (choosen from a thought out preset list).\n" +
                    "Best kept disabled if you are adding custom adventurer maps with datapack (check the wiki for more)").mainFeature();
            RANDOM_ADVENTURER_MAX_SEARCH_RADIUS = builder.comment("Maximum number of structure types from the tag that road signs will attempt to look for every time. Decrease to speed up search at the cost of making them not point to the nearest structure out of all. Also if made too low and in cases it were to pick a structure that only spawns very rarely, this would actually slow down the search")
                    .define("max_search_radius", 100, 1, 1000);
            RANDOM_ADVENTURER_MAPS_MAX_SEARCHES = builder.comment("Select a random structure to look for instead of iterating through all of the ones in the tag returning the closest. Turning on will make ones that have diff structures (aka all different ruined portals) show up more. Increasing the number past 1 will allow x random structures to be picked instead. this can possibly speed up search as it decreases chances to find far away ones")
                    .define("max_structures_searches", 1, 1, 1000);
            builder.pop();
            MAP_MARKERS = builder.comment("Enables beacons, lodestones, respawn anchors, beds, conduits, portals to be displayed on maps by clicking one of them with a map")
                    .define("block_map_markers", true);
            DEATH_MARKER = builder.comment("Shows a death marker on your map when you die. Requires a recovery compass in player inventory or similar")
                    .define("death_marker", DeathMarkerMode.WITH_COMPASS);
            if (PlatHelper.getPlatform().isForge()) {
                QUARK_QUILL = builder.comment("If Quark is installed adventurer maps will be replaced by adventurer quills. These will not lag the server when generating")
                        .define("quill_adventurer_maps", true);
                REPLACE_VANILLA_MAPS = builder.comment("If Quark is installed replaces buried treasure and mansion maps with their equivalent quill form. This removes the lag spike they create when generating")
                        .define("quill_vanilla_maps", true);
                QUILL_MIN_SEARCH_RADIUS = builder.comment("Miminum search radius for quill. Used to incrase the radius of vanilla searches. For reference buried treasures are at 50 and locate is at 100 chunks")
                        .define("min_search_radius", 75, 10, 600);
            } else {
                QUARK_QUILL = () -> false;
                REPLACE_VANILLA_MAPS = () -> false;
                QUILL_MIN_SEARCH_RADIUS = () -> 50;
            }
            TINTED_MAP = builder.comment("Makes blocks tagged as 'tinted_on_map' use their tint color. This allows for accurate biome colors for water and grass as well as other custom block that use any tint")
                    .define("tinted_blocks_on_maps", true);
            builder.pop();

            builder.icon("minecraft:enchanted_book").push("placeable_books");
            PLACEABLE_BOOKS = builder.comment("Allow books and enchanted books to be placed on the ground").mainFeature();
            MIXED_BOOKS = builder.comment("Allow all books to be placed both vertically and horizontally. Look down to lay them flat")
                    .define("mixed_books", false);
            builder.pop();

            builder.icon("minecraft:zombie_horse_spawn_egg").push("zombie_horse");
            ZOMBIE_HORSE = builder.comment("Feed a stack of rotten flesh to a skeleton horse to buff him up to a zombie horse")
                    .define("zombie_horse_conversion", true);
            ZOMBIE_HORSE_COST = builder.comment("Amount of rotten flesh needed")
                    .define("rotten_flesh", 64, 1, 1000);
            ZOMBIE_HORSE_UNDERWATER = builder.comment("Allows zombie horses to be ridden underwater")
                    .define("rideable_underwater", true);
            ZOMBIE_HORSE_CONVERSION = builder.comment("Convert a zombie horse back by feeding it a golden carrot")
                    .define("zombie_horse_inverse_conversion", true);
            builder.pop();

            builder.push("bad_luck_tweaks");
            BAD_LUCK_CAT = PlatHelper.getPlatform().isFabric() ? FALSE :
                    builder.comment("Hit a void cat, get the unluck")
                    .define("cat_unluck", true);
            BAD_LUCK_LIGHTNING = builder.comment("If you have unluck you are more likely to get hit by a lighting. Holding a lightning rod also causes this")
                    .define("lightning_unluck", true);
            builder.pop();

            builder.icon("minecraft:crafting_table").push("extra_crafting");
            ITEM_LORE = builder
                    .icon("minecraft:name_tag")
                    .comment("Adds a recipe to add 'lore' strings to an item by combining it with a named nametag")
                    .feature("item_lore");

            SUS_RECIPES = builder.icon("minecraft:suspicious_sand")
                    .comment("Adds recipes to craft suspicious gravel and suspicious sand")
                    .feature("sus_recipes");
            builder.pop();


            builder.icon("minecraft:slime_ball").push("slimed_effect");
            SLIMED_EFFECT = builder.mainFeature();
            THROWABLE_SLIMEBALLS = builder.comment("Allow slimeballs to be thrown")
                    .define("throwable_slimeballs", true);
            HINDERS_JUMP = builder.comment("Thrown slimeballs will shortly nerf the player jump height. Disable if you don't want this effect as it can be quite powerful")
                    .define("hinders_jump", SlimedJumpMode.NORMAL_DIFFICULTY);
            SLIME_DURATION = builder.comment("Duration of the slimed effect in ticks")
                    .define("duration", 300, 0, 1000);
            MUD_BALL_SLIMED = builder.comment("Makes Environmental mud balls apply a muddy version of the slimed effect (Environmental only)")
                    .define("environmental_mud_ball_compat", true);
            MUD_BALL_DURATION = builder.comment("Duration of the muddy effect in ticks. Longer than slimed since mud balls fly shorter")
                    .define("mud_ball_duration", 600, 0, 2000);
            SLIMED_PER_SIZE = builder.comment("Chance that a slime mob will apply slimed effect on successful attack. Multiplied by the slime size")
                    .define("chance_per_slime_size", 0.15d, 0, 1);
            builder.pop();

            builder.icon("minecraft:clock").push("clock_and_compass");
            CLOCK_CLICK = builder.comment("Allow to right click with a clock to display current time in numerical form")
                    .define("clock_right_click", true);

            COMPASS_CLICK = builder.comment("Allow to right click with a compass to display current coordinates in numerical form")
                    .define("compass_right_click", false);
            COMPASS_WORKS_IN_UNNATURAL_DIMENSIONS = builder.comment("Allow these features to work in dimensions like nether or end where normally clocks don't work")
                    .define("works_in_unnatural_dimensions", false);
            builder.pop();

            builder.icon("minecraft:piston").push("piston_tweaks");
            PUSH_BLOCK_ENTITIES = builder.comment("""
                            If true, pistons can push blocks that have a block entity (e.g. chests, furnaces). \
                            Blocks whose push reaction is BLOCK are still immovable regardless of this setting.
                            Quark takes priority here: while its 'pistons move tile entities' module is enabled \
                            this option does nothing and Quark handles piston moves instead, since the two \
                            implementations would otherwise both rebuild the moved block entity and wipe its \
                            contents. Turn that module off to use this one, which supports more cases (pulleys, \
                            cauldron filling, cooperative pistons).
                            Pulleys and ropes follow whichever implementation is active, so turning both off stops \
                            them from moving block entities too.""")
                    .define("push_block_entities", true);
            COOPERATIVE_PISTONS = builder.comment(
                    "If true, adjacent pistons facing the same direction can pool their 12-block push budget " +
                    "to move structures larger than a single piston could handle alone (e.g. two side-by-side " +
                    "pistons pushing a 24-block slime contraption). Only triggers when a single piston's " +
                    "vanilla resolve would fail.")
                    .define("cooperative_pistons", true);
            MOVED_CAULDRON_FILLING = builder.comment(
                            "If true, pushing an empty cauldron into a water or lava source (with a piston or a pulley) " +
                                    "fills it with that fluid, instead of leaving it empty. Also tops up cauldrons being moved.")
                    .define("moved_cauldron_filling", true);
            builder.pop();

            builder.pop();
        }

        public static void init() {
        }

    }

    public static class General {
        public static final Supplier<Double> RED_MERCHANT_SPAWN_MULTIPLIER;
        public static final Supplier<Boolean> CREATIVE_TAB;
        public static final Supplier<GenMode> DYNAMIC_ASSETS_GEN_MODE;
        public static final Supplier<Boolean> DISPENSERS;
        public static final Supplier<Boolean> SANITY_CHECKS_MESSAGES;

        static {
            ConfigBuilder builder = builderReference.get();

            builder.comment("General settings")
                    .icon("minecraft:bookshelf")
                    .push("general");
            DYNAMIC_ASSETS_GEN_MODE = builder.define("dynamic_assets_generation_mode", GenMode.CACHED);

            CREATIVE_TAB = builder.comment("Enable Creative Tab").define("creative_tab", false);

            DISPENSERS = builder.comment("Set to false to disable custom dispenser behaviors (i.e: filling jars) if for some reason they are causing trouble")
                    .gameRestart()
                    .define("dispensers", true);

            SANITY_CHECKS_MESSAGES = builder.comment("Disable startup messages and sanity check that the mod performs to inform of possible detected crashes that might occur due to issues")
                    .define("sanity_checks_messages", true);
            RED_MERCHANT_SPAWN_MULTIPLIER = builder.comment("slightly increase this or decrease this number to tweak the red merchant spawn chance. Won't spawn at 0 and will spawn twice as often on 2")
                    .define("red_merchant_spawn_multiplier", 1d, 0, 10);

            builder.pop();
        }

        public static void init() {
        }
    }
}
