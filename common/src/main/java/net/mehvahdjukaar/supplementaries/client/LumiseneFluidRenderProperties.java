package net.mehvahdjukaar.supplementaries.client;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;

public class LumiseneFluidRenderProperties {

    protected static final Identifier UNDERWATER_TEXTURE = Supplementaries.res("textures/block/lumisene/lumisene_underwater.png");
    protected static final Identifier SINGLE_STILL_TEXTURE = Supplementaries.res("block/lumisene/lumisene");
    protected static final Identifier SINGLE_FLOWING_TEXTURE = Supplementaries.res("block/lumisene/lumisene_flowing");
    protected static final Identifier[][] STILL_TEXTURES =
            Util.make(new Identifier[4][4], (textures) -> {
                for (int x = 0; x < 4; x++) {
                    for (int y = 0; y < 4; y++) {
                        textures[x][y] = Supplementaries.res("block/lumisene/lumisene_" + (4 * x + y));
                    }
                }
            });
    protected static final Identifier[][] FLOWING_TEXTURES =
            Util.make(new Identifier[2][2], (textures) -> {
                for (int x = 0; x < 2; x++) {
                    for (int y = 0; y < 2; y++) {
                        textures[x][y] = Supplementaries.res("block/lumisene/lumisene_flowing_" + (2 * x + y));
                    }
                }
            });

    public Identifier getStillTexture(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
        int x = Math.floorMod(pos.getZ(), 4);
        int y = Math.floorMod(pos.getX(), 4);
        return STILL_TEXTURES[x][y];
    }

    public Identifier getFlowingTexture(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
        if (true) return SINGLE_FLOWING_TEXTURE;
        int x = Math.floorMod(pos.getZ(), 2);
        int y = Math.floorMod(pos.getX(), 2);
        return FLOWING_TEXTURES[x][y];
    }
}
