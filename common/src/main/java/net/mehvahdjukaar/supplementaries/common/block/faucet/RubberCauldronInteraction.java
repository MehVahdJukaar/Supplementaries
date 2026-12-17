package net.mehvahdjukaar.supplementaries.common.block.faucet;

import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.supplementaries.integration.CompatObjects;
import net.mehvahdjukaar.supplementaries.reg.ModSoftFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

//for etcetera
class RubberCauldronInteraction implements FaucetTarget.BlState {

    @Override
    public Integer fill(Level level, BlockPos pos, BlockState state, FluidOffer offer) {
        Block cauldron = CompatObjects.RUBBER_CAULDRON.get();
        if (cauldron == null || !offer.fluid().is(ModSoftFluids.RUBBER.getHolder(level))) return null;

        if (!(cauldron.getStateDefinition().getProperty("solid") instanceof IntegerProperty prop)) return null;

        if (state.is(Blocks.CAULDRON)) {
            level.setBlockAndUpdate(pos, cauldron.defaultBlockState().setValue(prop, 1));
            return 1;
        }
        //already full (solid is the hardening stage), and rubber only goes in their cauldron
        return 0;
    }
}
