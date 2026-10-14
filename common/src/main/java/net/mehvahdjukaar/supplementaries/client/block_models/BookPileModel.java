package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.client.DummySprite;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.BookPileBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BookPileModel implements CustomBlockModel {

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        BookPileBlockTile.BooksList books = data.get(BookPileBlockTile.BOOKS_KEY);

        if (books != null && state != null) {
            emitter.sprite(DummySprite.INSTANCE);
            try (var builder = emitter.asVertexConsumer()) {
                BookPileBlockTileRenderer.renderBookPile(state.getBlock() instanceof BookPileHorizontalBlock,
                        books, new PoseStack(),
                        b -> builder,
                        0, OverlayTexture.NO_OVERLAY, state);
            }
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return RenderUtil.getBlockModel(Blocks.BOOKSHELF.defaultBlockState()).particleMaterial().sprite();
    }

    @Nullable
    @Override
    public Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return Pair.of(data.get(BookPileBlockTile.BOOKS_KEY), state);
    }
}
