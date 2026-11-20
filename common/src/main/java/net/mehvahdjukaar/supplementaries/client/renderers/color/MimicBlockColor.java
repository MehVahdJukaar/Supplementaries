package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.moonlight.api.block.IBlockHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public record MimicBlockColor(int layer) implements BlockTintSource {

    public static int getMimicColor(BlockState mimic, BlockAndTintGetter level, BlockPos pos, int layer) {
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(mimic, layer);
        return source == null ? -1 : source.colorInWorld(mimic, level, pos);
    }

    public static int col(BlockState state, BlockAndTintGetter level, BlockPos pos, int tint) {
        if (level.getBlockEntity(pos) instanceof IBlockHolder tile) {
            BlockState mimic = tile.getHeldBlock();

            if (mimic != null && !mimic.hasBlockEntity()) {
                return getMimicColor(mimic, level, pos, tint);
            }
        }
        return -1;
    }

    @Override
    public int color(BlockState state) {
        return -1;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
        return col(state, world, pos, layer);
    }


    public record NoParticle(int layer) implements BlockTintSource {

        @Override
        public int color(BlockState state) {
            return -1;
        }
        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
            if (layer == 0) return -1;
            return col(state, world, pos, layer);
        }
    }
}
