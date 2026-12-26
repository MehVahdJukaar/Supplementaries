package net.mehvahdjukaar.supplementaries.integration;

import mcp.mobius.waila.api.*;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TrappedPresentBlock;
import net.minecraft.world.level.block.state.BlockState;

public class WthitClientCompat implements IWailaClientPlugin, IBlockComponentProvider {
    @Override
    public void register(IClientRegistrar registrar) {
        registrar.override(this, TrappedPresentBlock.class);
    }

    @Override
    public BlockState getOverride(IBlockAccessor accessor, IPluginConfig config) {
        return ((TrappedPresentBlock) accessor.getBlock()).getDisguisedState(accessor.getBlockState());
    }
}
