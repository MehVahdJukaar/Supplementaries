package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceWallBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

import static net.mehvahdjukaar.supplementaries.reg.ModConstants.SCONCE_NAME_NETHER_BRASS;
import static net.mehvahdjukaar.supplementaries.reg.RegUtils.regBlock;
import static net.mehvahdjukaar.supplementaries.reg.RegUtils.regItem;

public class ArchitectsPalCompat {

    //nether brass
    public static final Supplier<Block> SCONCE_NETHER_BRASS = regBlock(SCONCE_NAME_NETHER_BRASS, p -> new SconceBlock(p, 14,
            CompatObjects.NETHER_BRASS_FLAME), () -> BlockBehaviour.Properties.ofFullCopy(ModRegistry.SCONCE.get()));
    public static final Supplier<Block> SCONCE_WALL_NETHER_BRASS = regBlock("sconce_wall_nether_brass", p -> new SconceWallBlock(p,
            CompatObjects.NETHER_BRASS_FLAME), () -> BlockBehaviour.Properties.ofFullCopy(ModRegistry.SCONCE.get())
            .overrideLootTable(SCONCE_NETHER_BRASS.get().getLootTable()));
    public static final Supplier<Item> SCONCE_ITEM_NETHER_BRASS = regItem(SCONCE_NAME_NETHER_BRASS, p -> new StandingAndWallBlockItem(
            SCONCE_NETHER_BRASS.get(), SCONCE_WALL_NETHER_BRASS.get(), Direction.DOWN, p), new Item.Properties());

    public static void init() {
        ModRegistry.SCONCES.add(SCONCE_ITEM_NETHER_BRASS);
    }

    public static void setupClient() {
        ClientHelper.registerRenderType(SCONCE_NETHER_BRASS.get(), RenderType.cutout());
        ClientHelper.registerRenderType(SCONCE_WALL_NETHER_BRASS.get(), RenderType.cutout());
    }
}
