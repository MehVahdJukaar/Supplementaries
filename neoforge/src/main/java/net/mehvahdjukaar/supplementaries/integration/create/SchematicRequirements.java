package net.mehvahdjukaar.supplementaries.integration.create;

/*
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public class SchematicRequirements {

    public static void register() {
        var holders = BuiltInRegistries.BLOCK.holders().iterator();
        while (holders.hasNext()) {
            Holder<Block> holder = holders.next();
            Block block = holder.value();
            Identifier key = holder.unwrapKey().orElseThrow().location();
            if (!key.getNamespace().equals(Supplementaries.MOD_ID)) continue;
            //create defaultOf already returns the right thing when the block has an item form
            if (block.asItem() != Items.AIR) continue;
            SchematicRequirementRegistries.BLOCKS.register(block, SchematicRequirements::fromDrops);
        }
    }

    private static ItemRequirement fromDrops(BlockState state, @Nullable BlockEntity be) {
        ServerLevel level;
        if (be != null && be.getLevel() instanceof ServerLevel sl) {
            level = sl;
        } else {
            MinecraftServer server = PlatHelper.getCurrentServer();
            if (server == null) return ItemRequirement.INVALID;
            level = server.overworld();
        }
        BlockPos pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, be);
        List<ItemStack> drops = state.getDrops(params);
        if (drops.isEmpty()) return ItemRequirement.INVALID;
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, drops);
    }
}
*/
