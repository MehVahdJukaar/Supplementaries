package net.mehvahdjukaar.supplementaries.reg;

import com.google.common.collect.ImmutableList;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

//Needed on both sides because...
public class ModTextures {

    //minecraft
    public static final Identifier WHITE_CONCRETE_TEXTURE = Identifier.withDefaultNamespace("block/white_concrete_powder");
    public static final Identifier SAND_TEXTURE = Identifier.withDefaultNamespace("block/sand");


    public static final Identifier FISHIES_TEXTURE = Supplementaries.res("block/fishies");
    public static final Identifier BELLOWS_TEXTURE = Supplementaries.res("block/bellows");
    public static final Identifier CLOCK_HAND_TEXTURE = Supplementaries.res("block/clock_hand");
    public static final Identifier BLACKBOARD_GRID = Supplementaries.res("block/blackboard_grid");
    public static final Identifier CANNON_TEXTURE = Supplementaries.res("block/cannon");
    public static final Identifier CANNON_LOADED_TEXTURE = Supplementaries.res("block/cannon_gunpowder");
    public static final Identifier CANNON_LIT_TEXTURE = Supplementaries.res("block/cannon_lit");


    public static final Identifier TIMBER_CROSS_BRACE_TEXTURE = Supplementaries.res("block/timber_cross_brace");
    public static final Identifier BLACKBOARD_TEXTURE = Supplementaries.res("block/blackboard");
    public static final Identifier BLACKBOARD_WHITE_TEXTURE = Supplementaries.res("block/blackboard_white");
    public static final Identifier BLACKBOARD_BLACK_TEXTURE = Supplementaries.res("block/blackboard_black");

    //entities
    public static final Identifier GLOBE_EARTH_TEXTURE = Supplementaries.res("textures/entity/globes/globe_the_world.png");
    public static final Identifier GLOBE_EARTH_TEXTURE_SEPIA = Supplementaries.res("textures/entity/globes/globe_the_world_sepia.png");
    public static final Identifier GLOBE_DEBUG_TEXTURE = Supplementaries.res("textures/entity/globes/globe_debug.png");
    public static final Identifier GLOBE_FLAT_TEXTURE = Supplementaries.res("textures/entity/globes/globe_flat.png");
    public static final Identifier GLOBE_FLAT_TEXTURE_SEPIA = Supplementaries.res("textures/entity/globes/globe_flat_sepia.png");
    public static final Identifier GLOBE_MOON_TEXTURE = Supplementaries.res("textures/entity/globes/globe_moon.png");
    public static final Identifier GLOBE_SUN_TEXTURE = Supplementaries.res("textures/entity/globes/globe_sun.png");
    public static final Identifier GLOBE_SHEARED_TEXTURE = Supplementaries.res("textures/entity/globes/globe_sheared.png");
    public static final Identifier GLOBE_SHEARED_SEPIA_TEXTURE = Supplementaries.res("textures/entity/globes/globe_sheared_sepia.png");
    public static final Identifier PIGNATA_TEXTURE = Supplementaries.res("textures/entity/pignata.png");
    public static final Identifier PARTY_CREEPER = Supplementaries.res("textures/item/party_hat.png");
    public static final Identifier ENDERMAN_HEAD = Supplementaries.res("textures/entity/enderman_head.png");
    public static final Identifier ENDERMAN_HEAD_EYES = Supplementaries.res("textures/entity/enderman_head_eyes.png");
    public static final Identifier SPIDER_HEAD = Supplementaries.res("textures/entity/spider_head.png");
    public static final Identifier SPIDER_HEAD_EYES = Supplementaries.res("textures/entity/spider_head_eyes.png");
    public static final Identifier CANNON_TRAJECTORY = Supplementaries.res("textures/entity/cannon_trajectory.png");
    public static final Identifier CANNON_TRAJECTORY_RED = Supplementaries.res("textures/entity/cannon_trajectory_charging.png");
    public static final Identifier CANNONBALL_TEXTURE = Supplementaries.res("textures/entity/cannonball.png");
    public static final Identifier ROPE_ARROW = Supplementaries.res("textures/entity/rope_arrow.png");
    public static final Identifier RED_MERCHANT = Supplementaries.res("textures/entity/misc/red_merchant.png");
    public static final Identifier RED_MERCHANT_CHRISTMAS = Supplementaries.res("textures/entity/misc/christmas_merchant.png");
    public static final Identifier ORANGE_MERCHANT = Supplementaries.res("textures/entity/misc/orange_merchant.png");
    public static final Identifier PLUNDERER = Supplementaries.res("textures/entity/plunderer.png");
    public static final Identifier STATUE = Supplementaries.res("textures/entity/statue.png");
    public static final Identifier HAT_STAND = Supplementaries.res("textures/entity/hat_stand.png");

    public static final Identifier THICK_GOLEM = Supplementaries.res("textures/entity/misc/iron_golem.png");
    public static final Identifier SEA_PICKLE_RICK = Supplementaries.res("textures/entity/misc/sea_pickle.png");
    public static final Identifier JAR_MAN = Supplementaries.res("textures/entity/misc/jar_man.png");
    public static final Identifier MUD_ENTITY_OVERLAY = Supplementaries.res("textures/entity/mud_overlay.png");
    public static final Identifier SLIME_ENTITY_OVERLAY = Supplementaries.res("textures/entity/slime_overlay.png");

    public static final Identifier ANTIQUABLE_FONT = Supplementaries.res("antiquable");

    //gui
    public static final Identifier MUD_GUI_OVERLAY = Supplementaries.res("textures/gui/mud_overlay.png");
    public static final Identifier SLIME_GUI_OVERLAY = Supplementaries.res("textures/gui/slime_overlay.png");
    public static final Identifier BLACKBOARD_GUI_TEXTURE = Supplementaries.res("textures/gui/blackboard.png");
    public static final Identifier CONFIG_BACKGROUND = Supplementaries.res("textures/gui/config_background.png");
    public static final Identifier CONFIG_GEAR = Supplementaries.res("config");
    public static final Identifier NOTICE_BOARD_GUI_TEXTURE = Supplementaries.res("textures/gui/notice_board_gui.png");
    public static final Identifier LUNCH_BASKET_GUI_TEXTURE = Supplementaries.res("textures/gui/lunch_basket_gui.png");
    public static final Identifier SACK_GUI_TEXTURE = Supplementaries.res("textures/gui/sack_gui.png");
    public static final Identifier PULLEY_BLOCK_GUI_TEXTURE = Supplementaries.res("textures/gui/pulley_block_gui.png");
    public static final Identifier PRESENT_GUI_TEXTURE = Supplementaries.res("textures/gui/present_gui.png");
    public static final Identifier PRESENT_EMPTY_GUI_TEXTURE = Supplementaries.res("textures/gui/present_empty_gui.png");
    public static final Identifier TRAPPED_PRESENT_GUI_TEXTURE = Supplementaries.res("textures/gui/trapped_present_gui.png");
    public static final Identifier CANNON_GUI_TEXTURE = Supplementaries.res("textures/gui/cannon_gui.png");
    public static final Identifier CANNON_OVERLAY_TEXTURE = Supplementaries.res("textures/gui/cannon_overlay.png");
    public static final Identifier RED_MERCHANT_GUI_TEXTURE = Supplementaries.res("textures/gui/red_merchant.png");
    public static final Identifier TATTERED_BOOK_GUI_TEXTURE = Supplementaries.res("textures/gui/tattered_book.png");
    public static final Identifier TATTERED_PAGE_FORWARD_HIGHLIGHTED_SPRITE = Supplementaries.res("book/page_forward_highlighted");
    public static final Identifier TATTERED_PAGE_FORWARD_SPRITE = Supplementaries.res("book/page_forward");
    public static final Identifier TATTERED_PAGE_BACKWARD_HIGHLIGHTED_SPRITE = Supplementaries.res("book/page_backward_highlighted");
    public static final Identifier TATTERED_PAGE_BACKWARD_SPRITE = Supplementaries.res("book/page_backward");

    //slots
    public static final Identifier BLACKBOARD_DYE_SPRITE = Supplementaries.res("blackboard/dye_button");
    public static final Identifier BLACKBOARD_DYE_OUTLINE_SPRITE = Supplementaries.res("blackboard/dye_outline");
    public static final Identifier BLACKBOARD_OUTLINE_SPRITE = Supplementaries.res("blackboard/outline");
    public static final Identifier TRAPPED_PRESENT_BUTTON_SPRITE = Supplementaries.res("trapped_present/button");
    public static final Identifier TRAPPED_PRESENT_BUTTON_HIGHLIGHTED_SPRITE = Supplementaries.res("trapped_present/button_highlighted");
    public static final Identifier TRAPPED_PRESENT_BUTTON_SELECTED_SPRITE = Supplementaries.res("trapped_present/button_selected");
    public static final Identifier TRAPPED_PRESENT_BUTTON_DISABLED_SPRITE = Supplementaries.res("trapped_present/button_disabled");
    public static final Identifier PRESENT_BUTTON_SPRITE = Supplementaries.res("present/button");
    public static final Identifier PRESENT_BUTTON_HIGHLIGHTED_SPRITE = Supplementaries.res("present/button_highlighted");
    public static final Identifier PRESENT_BUTTON_SELECTED_SPRITE = Supplementaries.res("present/button_selected");
    public static final Identifier PRESENT_BUTTON_DISABLED_SPRITE = Supplementaries.res("present/button_disabled");
    public static final Identifier PRESENT_OVERLAY_SPRITE = Supplementaries.res("present/overlay");
    public static final Identifier CANNON_POWER_SPRITE = Supplementaries.res("cannon/power");
    public static final Identifier CANNON_POWER_HOVERED_SPRITE = Supplementaries.res("cannon/power_highlighted");
    public static final Identifier CANNON_EMPTY_SPRITE = Supplementaries.res("cannon/empty");
    public static final Identifier CANNON_EMPTY_HOVERED_SPRITE = Supplementaries.res("cannon/empty_highlighted");
    public static final Identifier CANNON_DEPLETED_SPRITE = Supplementaries.res("cannon/depleted");
    public static final Identifier CANNON_DEPLETED_HOVERED_SPRITE = Supplementaries.res("cannon/depleted_highlighted");
    public static final Identifier CANNON_MANEUVER_SPRITE = Supplementaries.res("cannon/maneuver");
    public static final Identifier CANNON_MANEUVER_HOVERED_SPRITE = Supplementaries.res("cannon/maneuver_highlighted");
    public static final Identifier CANNON_MANEUVER_DISABLED_SPRITE = Supplementaries.res("cannon/maneuver_disabled");
    public static final Identifier CANNON_HOTBAR_SPRITE = Supplementaries.res("hud/cannon_hotbar");
    public static final Identifier CANNON_TRAJECTORY_0_SPRITE = Supplementaries.res("hud/cannon_trajectory_0");
    public static final Identifier CANNON_TRAJECTORY_1_SPRITE = Supplementaries.res("hud/cannon_trajectory_1");
    public static final Identifier CANNON_TRAJECTORY_2_SPRITE = Supplementaries.res("hud/cannon_trajectory_2");
    public static final Identifier CANNON_TRAJECTORY_SHOWN_SPRITE = Supplementaries.res("hud/cannon_trajectory_shown");
    public static final Identifier CANNON_TRAJECTORY_HIDDEN_SPRITE = Supplementaries.res("hud/cannon_trajectory_hidden");
    public static final Identifier CANNON_CROSSHAIR_HIT_SPRITE = Supplementaries.res("hud/cannon_crosshair_hit");
    public static final Identifier CANNON_CROSSHAIR_MISS_SPRITE = Supplementaries.res("hud/cannon_crosshair_miss");
    public static final Identifier CANNON_CROSSHAIR_AIM_SPRITE = Supplementaries.res("hud/cannon_crosshair_aim");
    public static final Identifier CANNON_CHARGE_BACKGROUND_SPRITE = Supplementaries.res("hud/cannon_charge_background");
    public static final Identifier CANNON_CHARGE_PROGRESS_SPRITE = Supplementaries.res("hud/cannon_charge_progress");
    public static final Identifier SELECTABLE_ITEM_BAR = Supplementaries.res("hud/selectable_item_bar");
    public static final Identifier SELECTABLE_ITEM_OVERLAY = Supplementaries.res("hud/selectable_item_overlay");
    public static final Identifier SLOT_SPRITE = Supplementaries.res("slot");
    public static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_back");
    public static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_front");

    public static final Identifier BOOK_ENCHANTED_TEXTURES = Supplementaries.res("block/books/book_enchanted");
    public static final Identifier BOOK_TOME_TEXTURES = Supplementaries.res("block/books/book_tome");
    public static final Identifier BOOK_WRITTEN_TEXTURES = Supplementaries.res("block/books/book_written");
    public static final Identifier BOOK_AND_QUILL_TEXTURES = Supplementaries.res("block/books/book_and_quill");
    public static final Identifier BOOK_ANTIQUE_TEXTURES = Supplementaries.res("block/books/book_antique");
    public static final Identifier BUBBLE_BLOCK_TEXTURE = Supplementaries.res("block/bubble_block");
    public static final Identifier BUBBLE_BLOCK_COLORS_TEXTURE = Supplementaries.res("block/bubble_block_colors");

    public static final Identifier FLAG_ICON = Supplementaries.res("item/gui_slots/empty_slot_flag");
    public static final Identifier MAP_ICON = Supplementaries.res("item/gui_slots/empty_slot_map");
    public static final Identifier ROPE_ICON = Supplementaries.res("item/gui_slots/empty_slot_rope");
    public static final Identifier CHAIN_ICON = Supplementaries.res("item/gui_slots/empty_slot_chain");
    public static final Identifier BANNER_PATTERN_ICON = Supplementaries.res("item/gui_slots/empty_slot_banner_pattern");
    public static final Identifier BOOK_ICON = Supplementaries.res("item/gui_slots/empty_slot_book");
    public static final Identifier ANTIQUE_INK_ICON = Supplementaries.res("item/gui_slots/empty_slot_antique_ink");
    public static final Identifier MAP_ATLAS_ICON = Supplementaries.res("item/gui_slots/empty_slot_map_atlas");
    public static final Identifier PAPER_ICON = Supplementaries.res("item/gui_slots/empty_slot_paper");
    public static final Identifier GLASS_PANE_ICON = Supplementaries.res("item/gui_slots/empty_slot_glass_pane");


    public static final List<Identifier> CARTOGRAPHY_INGREDIENTS_ICONS = Util.make(() -> {
        var l = new ArrayList<Identifier>();
        l.add(PAPER_ICON);
        l.add(GLASS_PANE_ICON);
        if (CommonConfigs.Tools.ANTIQUE_INK_ENABLED.get()) {
            l.add(ANTIQUE_INK_ICON);
        }
        if (CompatHandler.MAPATLAS) {
            l.add(MAP_ATLAS_ICON);
        }
        return ImmutableList.copyOf(l);
    });

    public static final List<Identifier> MAP_ICONS = Util.make(() -> {
        var l = new ArrayList<Identifier>();
        l.add(MAP_ICON);
        if (CompatHandler.MAPATLAS) {
            l.add(MAP_ATLAS_ICON);
        }
        return ImmutableList.copyOf(l);
    });

    public static final List<Identifier> PULLEY_SLOT_ICONS =
            List.of(ROPE_ICON, CHAIN_ICON);

    public static final List<Identifier> NOTICE_BOARD_SLOT_ICONS =
            List.of(MAP_ICON, BANNER_PATTERN_ICON, BOOK_ICON);

}