package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.DummySprite;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.BuntingBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BuntingBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class RopeBuntingsBakedModel implements CustomBlockModel {

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        Boolean b = data.get(BuntingBlockTile.IS_FANCY);
        if (b != null && !b) {
            DyeColor north = data.get(BuntingBlockTile.NORTH_BUNTING);
            DyeColor south = data.get(BuntingBlockTile.SOUTH_BUNTING);
            DyeColor east = data.get(BuntingBlockTile.EAST_BUNTING);
            DyeColor west = data.get(BuntingBlockTile.WEST_BUNTING);
            PoseStack poseStack = new PoseStack();
            poseStack.translate(0.5, 0.5, 0.5);
            emitter.sprite(DummySprite.INSTANCE).ambientOcclusion(false);

            try (var builder = emitter.asVertexConsumer()) {
                if (north != null) {
                    BuntingBlockTileRenderer.renderBunting(north, Direction.NORTH,
                            0, poseStack, builder, null,
                            0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0);
                }
                if (south != null) {
                    BuntingBlockTileRenderer.renderBunting(south, Direction.SOUTH,
                            0, poseStack, builder, null,
                            0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0);
                }
                if (east != null) {
                    BuntingBlockTileRenderer.renderBunting(east, Direction.EAST,
                            0, poseStack, builder, null,
                            0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0);
                }
                if (west != null) {
                    BuntingBlockTileRenderer.renderBunting(west, Direction.WEST,
                            0, poseStack, builder, null,
                            0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0);
                }
            } catch (Exception ignored) {
                Supplementaries.error();
            }
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return RenderUtil.getBlockModel(ModRegistry.ROPE.get().defaultBlockState()).particleMaterial().sprite() ;
    }

    @Override
    public @Nullable Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return new Key(data.get(BuntingBlockTile.IS_FANCY),
                data.get(BuntingBlockTile.NORTH_BUNTING), data.get(BuntingBlockTile.SOUTH_BUNTING),
                data.get(BuntingBlockTile.EAST_BUNTING), data.get(BuntingBlockTile.WEST_BUNTING));
    }

    private record Key(Boolean fancy, DyeColor north, DyeColor south, DyeColor east, DyeColor west) {
    }
}
