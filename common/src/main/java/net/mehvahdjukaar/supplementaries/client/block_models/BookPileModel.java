package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.BookPileBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class BookPileModel implements CustomBlockModel {

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        BookPileBlockTile.BooksList books = data.get(BookPileBlockTile.BOOKS_KEY);

        if (books != null && state != null) {
            BookPileBlockTileRenderer.forEachBook(state.getBlock() instanceof BookPileHorizontalBlock,
                    books, new PoseStack(), state, (poseStack, b) -> {
                        BlockStateModel model = ClientHelper.getStandaloneModel(b.getModel());
                        if (model == null) return;
                        emitter.transform(new Matrix4f(poseStack.last().pose()));
                        emitter.emitAll(model, null, null, null, random);
                    });
            emitter.transform((Matrix4f) null);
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
