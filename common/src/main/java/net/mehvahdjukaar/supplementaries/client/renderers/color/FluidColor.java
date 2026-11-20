package net.mehvahdjukaar.supplementaries.client.renderers.color;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.fluids.client.SoftFluidColors;
import net.mehvahdjukaar.moonlight.api.block.ISoftFluidTankProvider;
import net.mehvahdjukaar.supplementaries.common.items.components.SoftFluidTankView;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record FluidColor(boolean flowing) implements BlockTintSource, ItemTintSource {

    public static final MapCodec<FluidColor> CODEC = Codec.BOOL.fieldOf("flowing").xmap(FluidColor::new, FluidColor::flowing);


    @Override
    public int color(BlockState state) {
        return -1;
    }


    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ISoftFluidTankProvider bh) {
            var t = bh.getSoftFluidTank();

            return ARGB.opaque(flowing ? SoftFluidColors.getCachedFlowingColor(t, level, pos) : SoftFluidColors.getCachedStillColor(t, level, pos));
        }
        return -1;
    }

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        SoftFluidTankView tank = itemStack.get(ModComponents.SOFT_FLUID_CONTENT.get());
        if (tank != null && level != null) {
            var inner = tank.getTankUnsafe();
            return ARGB.opaque(flowing ? SoftFluidColors.getCachedFlowingColor(inner, (BlockAndTintGetter) level, null) :
                    SoftFluidColors.getCachedStillColor(inner, (BlockAndTintGetter) level, null));
        }
        return ARGB.opaque(0);
    }

    @Override
    public MapCodec<FluidColor> type() {
        return CODEC;
    }
}
