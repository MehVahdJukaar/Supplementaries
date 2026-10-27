package net.mehvahdjukaar.supplementaries.client.block_models;

import net.mehvahdjukaar.moonlight.api.block.MimicBlock;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FrameBlockBakedModel implements CustomBlockModel {

    private final BlockStateModel overlay;

    public FrameBlockBakedModel(BlockStateModel overlay) {
        this.overlay = overlay;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        if (state != null) {
            BlockState mimic = data.get(ModBlockProperties.MIMIC);
            if (mimic == null || (mimic.isAir())) {
                // emitter.emitAll(RenderUtil.getBlockModel(state.setValue(FrameBlock.HAS_BLOCK, false)), level, pos, state, random);
                emitter.emitBlock(state.setValue(FrameBlock.HAS_BLOCK, false), level, pos, random);

                return;
            }

            if (!(mimic.getBlock() instanceof MimicBlock)) {
                emitter.emitBlock(mimic, level, pos, random);
            }

            emitter.emitAll(this.overlay, level, pos, state, random);
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return RenderUtil.getBlockSprite(ModTextures.TIMBER_CROSS_BRACE_TEXTURE);
    }

    @Nullable
    @Override
    public Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return new Key(data.get(ModBlockProperties.MIMIC), state);
    }

    private record Key(BlockState mimic, BlockState state) {
    }
}
