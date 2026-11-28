package net.mehvahdjukaar.supplementaries.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IBreakProtected {

    boolean canPlayerBreak(Level level, BlockPos pos, BlockState state, Player player);
}
