package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.moonlight.api.block.IBlockHolder;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record FlowerBoxColor(int slot) implements BlockTintSource {

    @Override
    public int color(BlockState state) {
        return -1;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
        if (world.getBlockEntity(pos) instanceof IBlockHolder bh) {
            BlockState mimic = bh.getHeldBlock(slot);

            if (mimic != null) {
                return MimicBlockColor.getMimicColor(mimic, world, pos, 0);
            }
        }
        return -1;
    }
}
