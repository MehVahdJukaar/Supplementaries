package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.supplementaries.common.block.blocks.CogBlock;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CogBlockColor implements BlockColor {

    private static final int[] COLORS = new int[16];

    static {
        for (int i = 0; i <= 15; ++i) {
            float f = i / 15.0F;
            float f1 = f * 0.5F + (f > 0.0F ? 0.5F : 0.3F);
            float f2 = Mth.clamp(f * f * 0.5F - 0.3F, 0.0F, 1.0F);
            float f3 = Mth.clamp(f * f * 0.6F - 0.7F, 0.0F, 1.0F);
            COLORS[i] = Mth.color(f1, f2, f3);
        }
    }

    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter reader, @Nullable BlockPos pos, int color) {
        if (color != 1) return -1;
        return COLORS[state.getValue(CogBlock.POWER)];
    }
}