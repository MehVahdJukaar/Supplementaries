package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.moonlight.api.fluids.client.SoftFluidColors;
import net.mehvahdjukaar.moonlight.api.block.ISoftFluidTankProvider;
import net.mehvahdjukaar.supplementaries.common.items.components.SoftFluidTankView;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record FluidColor(boolean flowing) implements BlockColor, ItemColor {

    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tint) {
        if (level != null && pos != null) {
            if (level.getBlockEntity(pos) instanceof ISoftFluidTankProvider bh) {
                if (tint == 1) {
                    var tank = bh.getSoftFluidTank();
                    //temp
                    return flowing ? SoftFluidColors.getCachedFlowingColor(tank, level, pos) : SoftFluidColors.getCachedStillColor(tank, level, pos);
                }
            }
        }
        return -1;
    }

    @Override
    public int getColor(ItemStack itemStack, int i) {
        SoftFluidTankView tank = itemStack.get(ModComponents.SOFT_FLUID_CONTENT.get());
        Level level = Minecraft.getInstance().level;
        if (tank != null && level != null) {
            var inner = tank.getTankUnsafe();
            return flowing ? SoftFluidColors.getCachedFlowingColor(inner, level,  null) :
                    SoftFluidColors.getCachedStillColor(inner,  level, null);
        }
        return 0;
    }
}

