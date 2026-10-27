package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.math.Transformation;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadBatch;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.BlackboardTextureManager;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BlackboardBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class BlackboardBakedModel implements CustomBlockModel {

    private final BlockStateModel frame;

    public BlackboardBakedModel(BlockStateModel frame) {
        this.frame = frame;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        emitter.emitAll(frame, level, pos, state, random);

        if (state == null) return;
        BlackboardData key = data.get(BlackboardBlockTile.BLACKBOARD_KEY);
        if (key == null) return;

        Direction dir = state.getValue(BlackboardBlock.FACING);

        emitter.emitAll(BlackboardTextureManager.getInstance(key).getOrCreateModel(dir, this::generateQuads));
    }

    private QuadBatch generateQuads(BlackboardTextureManager.BlackboardVisuals blackboard, Direction dir) {
        byte[][] pixels = blackboard.getPixels();
        boolean emissive = blackboard.isGlow();
        TextureAtlasSprite black = RenderUtil.getBlockSprite(ModTextures.BLACKBOARD_BLACK_TEXTURE);
        TextureAtlasSprite white = RenderUtil.getBlockSprite(ModTextures.BLACKBOARD_WHITE_TEXTURE);

        QuadBatch.Recorder recorder = QuadBatch.recorder();
        recorder.transform(new Transformation(new Matrix4f().rotate(RotHlpr.rot(dir))));

        for (int x = 0; x < pixels.length; x++) {
            int length = 0;
            int startY = 0;
            byte prevColor = pixels[0][x];
            for (int y = 0; y <= pixels[x].length; y++) {
                Byte current = null;
                if (y < pixels[x].length) {
                    byte b = pixels[x][y];
                    if (prevColor == b) {
                        length++;
                        continue;
                    }
                    current = b;
                }
                //draws prev quad
                int tint = 255 << 24 | BlackboardBlock.colorFromByte(prevColor);
                createPixelQuad(recorder, (15 - x) / 16F, (16 - length - startY) / 16f, 1 / 16f, length / 16f,
                        prevColor == 0 ? black : white, tint, prevColor != 0 && emissive);

                startY = y;
                if (current != null) {
                    prevColor = current;
                }
                length = 1;
            }
        }
        return recorder.build();
    }


    public static void createPixelQuad(QuadEmitter emitter, float x, float y, float width, float height, TextureAtlasSprite sprite,int color, boolean emissive) {
        float u0 = 1 - x;
        float v0 = 1 - y;
        float u1 = 1 - (x + width);
        float v1 = 1 - (y + height);

        emitter.sprite(sprite).color(color).lightEmission(emissive ? 15 : 0);
        putVertex(emitter, 0, x + width, y + height, u1, v1);
        putVertex(emitter, 1, x + width, y, u1, v0);
        putVertex(emitter, 2, x, y, u0, v0);
        putVertex(emitter, 3, x, y + height, u0, v1);
        emitter.emit();
    }

    private static void putVertex(QuadEmitter emitter, int vertex, float x, float y, float u, float v) {
        //I hate this. Forge seems to have some rounding errors with numbers close to 0 that aren't 0 resulting in incorrect shading
        emitter.pos(vertex, Math.round(x * 16) / 16f, Math.round(y * 16) / 16f, 1 - 5 / 16f)
                .uv(vertex, u / 16, v / 16)
                .normal(vertex, 0, 0, -1);
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return this.frame.particleMaterial().sprite();
    }

    @Override
    public @Nullable Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return new Key(data.get(BlackboardBlockTile.BLACKBOARD_KEY), state);
    }

    private record Key(BlackboardData blackboard, BlockState state) {
    }
}
