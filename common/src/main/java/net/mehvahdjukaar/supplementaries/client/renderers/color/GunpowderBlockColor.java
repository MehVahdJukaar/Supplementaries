package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.supplementaries.common.block.blocks.GunpowderBlock;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;

public class GunpowderBlockColor implements BlockTintSource {

    private static final int[] COLORS = new int[9];

    static {
        for (int i = 0; i < 9; i++) {
            float litAmount = i / 8.0F;
            float red = litAmount * 0.7F + 0.3F;

            float green = litAmount * litAmount * 0.4F + 0.3F;
            float blue = 0.3F;

            if (green < 0.0F) {
                green = 0.0F;
            }

            if (blue < 0.0F) {
                blue = 0.0F;
            }

            int redInt = Mth.clamp(Mth.floor(red * 255), 0, 255);
            int greenInt = Mth.clamp(Mth.floor(green * 255), 0, 255);
            int blueInt = Mth.clamp(Mth.floor(blue * 255), 0, 255);
            COLORS[i] = ARGB.color(255, redInt, greenInt, blueInt);

            //if(i==0) COLORS[i] = 0xffffff;
            // return 6579300;
        }
    }

    public static int getColor(float f) {
        return COLORS[Mth.clamp((int) (f * 8), 0, 8)];
    }

    @Override
    public int color(BlockState state) {
        return COLORS[state.getValue(GunpowderBlock.BURNING)];
    }


    @Override
    public Set<Property<?>> relevantProperties() {
        return Set.of(GunpowderBlock.BURNING);
    }
}