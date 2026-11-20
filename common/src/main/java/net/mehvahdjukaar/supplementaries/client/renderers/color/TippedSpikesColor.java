package net.mehvahdjukaar.supplementaries.client.renderers.color;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BambooSpikesBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record TippedSpikesColor(int layer) implements BlockTintSource, ItemTintSource {

    public static final MapCodec<TippedSpikesColor> CODEC = Codec.INT.fieldOf("layer").xmap(TippedSpikesColor::new, TippedSpikesColor::layer);


    //not using concurrent hashmap cause its slow since its blocking. only one thread should access these anyways but we never know
    private static final ThreadLocal<Int2IntMap> CACHED_COLORS_0 = ThreadLocal.withInitial(Int2IntOpenHashMap::new);
    private static final ThreadLocal<Int2IntMap> CACHED_COLORS_1 = ThreadLocal.withInitial(Int2IntOpenHashMap::new);

    private static int getCachedColor(int base, int tint) {
        return switch (tint) {
            case 1 -> CACHED_COLORS_0.get().computeIfAbsent(base, b -> getProcessedColor(base, 0));
            case 2 -> CACHED_COLORS_1.get().computeIfAbsent(base, b -> getProcessedColor(base, 1));
            default -> -1;
        };
    }

    private static int getProcessedColor(int rgb, int tint) {
        var hsl = new RGBColor(rgb).asHSL();
        float h = hsl.hue();
        if (tint == 1) {
            boolean b = h > 0.16667f && h < 0.6667f;
            float i = b ? -0.04f : +0.04f;
            h = (h + i) % 1f;
        }

        hsl = ColorHelper.prettyfyColor(hsl.withHue(h));
        float s = hsl.saturation();
        //0.7,0.6
        s = tint == 0 ? (s * 0.81f) : s * 0.74f;
        return ARGB.opaque(hsl.withSaturation(s).asRGB().toInt());
    }

    @Override
    public int color(BlockState state) {
        return -1;
    }


    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
        if (world.getBlockEntity(pos) instanceof BambooSpikesBlockTile tile) {
            int color = tile.getColor();
            return getCachedColor(color, layer);
        }
        //not actually sure why I need this since quark seems to handle moving tiles pretty well
        else if (CompatHandler.QUARK) {
            if (world instanceof Level level) {
                if (QuarkCompat.getMovingBlockEntity(pos, state, level) instanceof BambooSpikesBlockTile t) {
                    int color = t.getColor();

                    return getCachedColor(color, layer);
                }
            }
        }
        return -1;
    }


    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        if (layer == 0) return -1;
        return getCachedColor(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor(), layer);
    }

    @Override
    public MapCodec<TippedSpikesColor> type() {
        return CODEC;
    }
}
