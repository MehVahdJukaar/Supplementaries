package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.block.MimicBlock;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeKnotBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import static net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeKnotBlock.*;

public class RopeKnotBlockBakedModel implements CustomBlockModel {

    private final BlockStateModel knot;

    public RopeKnotBlockBakedModel(BlockStateModel knot) {
        this.knot = knot;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        //mimic
        BlockState mimic = data.get(ModBlockProperties.MIMIC);
        if (mimic != null && !(mimic.getBlock() instanceof MimicBlock) && !mimic.isAir()) {
            emitter.emitBlock(mimic, level, pos, random);
        }

        //knot & rope
        //TODO: add framed block stuff
        if (state != null && state.getBlock() instanceof AbstractRopeKnotBlock) {
            BlockState rope = ModRegistry.ROPE.get().defaultBlockState()
                    .setValue(UP, state.getValue(UP))
                    .setValue(DOWN, state.getValue(DOWN))
                    .setValue(NORTH, state.getValue(NORTH))
                    .setValue(SOUTH, state.getValue(SOUTH))
                    .setValue(EAST, state.getValue(EAST))
                    .setValue(WEST, state.getValue(WEST));

            //rope
            emitter.emitBlock(rope, level, pos, random);

            emitter.emitAll(this.knot, level, pos, state, random); //knot
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        BlockState mimic = data.get(ModBlockProperties.MIMIC);
        if (mimic != null && !mimic.isAir()) return RenderUtil.getBlockModel(mimic).particleMaterial().sprite();
        return this.knot.particleMaterial().sprite();
    }

    @Override
    public @Nullable Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return Pair.of(data.get(ModBlockProperties.MIMIC), state);
    }

}
