package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.supplementaries.common.block.blocks.CogBlock;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;

public class CogBlockColor implements BlockTintSource {

    private static final int[] COLORS = new int[16];

    static {
        for (int i = 0; i <= 15; ++i) {
            float f = i / 15.0F;
            float f1 = f * 0.5F + (f > 0.0F ? 0.5F : 0.3F);
            float f2 = Mth.clamp(f * f * 0.5F - 0.3F, 0.0F, 1.0F);
            float f3 = Mth.clamp(f * f * 0.6F - 0.7F, 0.0F, 1.0F);
            COLORS[i] = ARGB.colorFromFloat(1, f1, f2, f3);
        }
    }

    @Override
    public int color(BlockState state) {
        return COLORS[state.getValue(CogBlock.POWER)];
    }

    @Override
    public Set<Property<?>> relevantProperties() {
        return Set.of(CogBlock.POWER);
    }
}
