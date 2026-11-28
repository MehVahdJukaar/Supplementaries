package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import net.mehvahdjukaar.supplementaries.common.block.blocks.GunpowderBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.LightUpBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GunpowderBlock.class)
public abstract class SelfGunpowderMixin extends LightUpBlock {
    protected SelfGunpowderMixin(Properties arg) {
        super(arg);
    }

    // TODO fabric

    //*
     //* Called upon the block being destroyed by an explosion
    @Override
    public void onBlockExploded(BlockState state, ServerLevel world, BlockPos pos, Explosion explosion) {
        if (this.canSurvive(state, world, pos)) {
            this.tryLightUp(null, state, pos, world, FireSoundType.FLAMING_ARROW);
        } else {
            super.onBlockExploded(state, world, pos, explosion);
        }
    }
}
