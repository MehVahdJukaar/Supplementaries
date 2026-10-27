package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.DummySprite;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.SignPostBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FramedBlocksCompat;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SignPostBlockBakedModel implements CustomBlockModel {

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        BlockState mimic = data.get(ModBlockProperties.MIMIC);
        Boolean isFramed = data.get(ModBlockProperties.FRAMED);
        SignPostBlockTile.Sign up = data.get(ModBlockProperties.SIGN_UP);
        SignPostBlockTile.Sign down = data.get(ModBlockProperties.SIGN_DOWN);
        Float zOffset = data.get(ModBlockProperties.RENDER_OFFSET);

        boolean framed = CompatHandler.FRAMEDBLOCKS && (isFramed != null && isFramed);

        //always solid.
        if (mimic != null && !mimic.isAir()) {
            if (framed) {
                //TODO: fix
                mimic = FramedBlocksCompat.getFramedFence();
            }
            emitter.emitBlock(mimic, level, pos, random);
        }

        if (up != null && down != null) {
            emitter.sprite(DummySprite.INSTANCE).ambientOcclusion(false); //looks bad as they go beyond 1 block
            try (var builder = emitter.asVertexConsumer()) {
                SignPostBlockTileRenderer.renderSigns(new PoseStack(), builder, 0, 0, up, down, zOffset);
            } catch (Exception e) {
                Supplementaries.error();
            }
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        BlockState mimic = data.get(SignPostBlockTile.MIMIC_KEY);
        //BakedModel model = blockModelShaper.getBlockModel(mimic);
        if (mimic != null && !mimic.isAir()) return RenderUtil.getBlockModel(mimic).particleMaterial().sprite();

        var sign = data.get(SignPostBlockTile.SIGN_UP_KEY);
        if (sign == null || !sign.active()) {
            sign = data.get(SignPostBlockTile.SIGN_DOWN_KEY);
        }
        if (sign != null && sign.active()) {
            return RenderUtil.getBlockModel(sign.woodType().planks.defaultBlockState()).particleMaterial().sprite();
        }
        return RenderUtil.getBlockModel(Blocks.OAK_PLANKS.defaultBlockState()).particleMaterial().sprite();
    }

    @Override
    public @Nullable Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return new Key(data.get(ModBlockProperties.MIMIC), data.get(ModBlockProperties.SIGN_UP),
                data.get(ModBlockProperties.SIGN_DOWN), data.get(ModBlockProperties.RENDER_OFFSET));
    }

    private record Key(BlockState mimic, SignPostBlockTile.Sign up, SignPostBlockTile.Sign down, Float offset) {
    }
}
