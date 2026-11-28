package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FrameBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FrameBlock.class)
public abstract class SelfFrameMixin extends Block {

    protected SelfFrameMixin(Properties arg) {
        super(arg);
    }

    @Override
    public float getEnchantPowerBonus(BlockState state, BlockGetter world, BlockPos pos) {
        if (world.getBlockEntity(pos) instanceof FrameBlockTile tile) {
            BlockState held = tile.getHeldBlock();
            return held.getBlock().getEnchantPowerBonus(held, world, pos);
        }
        return 0;
    }

}
