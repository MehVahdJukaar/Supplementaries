package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import net.mehvahdjukaar.supplementaries.common.block.IBreakProtected;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NetheriteDoorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NetheriteTrapdoorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SafeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({SafeBlock.class, NetheriteDoorBlock.class, NetheriteTrapdoorBlock.class})
public abstract class SelfBreakProtectedMixin extends Block implements IBreakProtected {
    protected SelfBreakProtectedMixin(Properties arg) {
        super(arg);
    }

    //break protection
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level world, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        if (!this.canPlayerBreak(world, pos, state, player)) {
            return false;
        }
        return super.onDestroyedByPlayer(state, world, pos, player, toolStack, willHarvest, fluid);
    }
}
