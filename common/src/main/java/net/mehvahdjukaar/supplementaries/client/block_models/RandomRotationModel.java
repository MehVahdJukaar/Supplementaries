package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.math.Transformation;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadBatch;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public class RandomRotationModel implements CustomBlockModel {

    // Precompute to avoid race conditions due to sodium and company
    private final QuadBatch[] quadCache = new QuadBatch[4];
    private final BlockStateModel wrapped;

    public RandomRotationModel(BlockStateModel wrapped) {
        this.wrapped = wrapped;

        List<BlockStateModelPart> parts = new ArrayList<>();
        ClientHelper.collectModelParts(wrapped, null, null, null, RandomSource.create(42), parts); // deterministic seed
        for (int i = 0; i < 4; i++) {
            float angle = i * 90f;
            quadCache[i] = buildRotatedQuads(parts, angle);
        }
    }

    private static QuadBatch buildRotatedQuads(List<BlockStateModelPart> parts, float angle) {
        QuadBatch.Recorder recorder = QuadBatch.recorder();
        for (BlockStateModelPart part : parts) {
            for (Direction cullFace : Direction.values()) {
                emitRotated(recorder, part.getQuads(cullFace), cullFace, angle);
            }
            emitRotated(recorder, part.getQuads(null), null, angle);
        }
        return recorder.build();
    }

    private static void emitRotated(QuadEmitter emitter, List<BakedQuad> quads, @Nullable Direction cullFace, float angle) {
        emitter.cullFace(cullFace);
        for(BakedQuad q : quads) {
            Quaternionf spin = new Quaternionf().rotateAxis(angle * Mth.DEG_TO_RAD, q.direction().step());
            emitter.transform(new Transformation(new Matrix4f().rotate(spin)));
            emitter.fromQuad(q).emit();
        }
        emitter.transform((Matrix4f) null);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        int index = random.nextInt(4);
        emitter.emitAll(quadCache[index]);
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return this.wrapped.particleMaterial().sprite();
    }
}
