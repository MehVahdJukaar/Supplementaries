package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.CustomUnbakedModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidRegistry;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GobletBakedModel implements CustomBlockModel {

    private final BlockStateModel goblet;
    private final BlockStateModel liquid;

    public GobletBakedModel(BlockStateModel goblet, BlockStateModel liquid) {
        this.goblet = goblet;
        this.liquid = liquid;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state,RandomSource random, ExtraModelData data) {
        emitter.emitAll(this.goblet, level, pos, state, random);

        // Level clientLevel = Minecraft.getInstance().level;
        ClientLevel clientLevel = Minecraft.getInstance().level;
        ResourceKey<SoftFluid> fluidKey = data.get(ModBlockProperties.FLUID);
        if (clientLevel == null || fluidKey == null) return;
        SoftFluid fluid = SoftFluidRegistry.get(clientLevel.registryAccess()).getValue(fluidKey);
        if (fluid == null) return;

        TextureAtlasSprite sprite = RenderUtil.getBlockSprite(fluid.getStillTexture());
        for (BakedQuad q : CustomBlockModel.collectQuads(this.liquid, level, pos, state, random)) {
            emitter.fromQuad(q)
                    .sprite(sprite)
                    .ambientOcclusion(false)
                    .lightEmission(fluid.getEmissivity())
                    .forceTranslucent(true)
                    .emit();
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return this.goblet.particleMaterial().sprite();
    }

    @Override
    public @Nullable Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                        RandomSource random, ExtraModelData data) {
        return new Key(data.get(ModBlockProperties.FLUID), state);
    }

    private record Key(ResourceKey<SoftFluid> fluid, BlockState state) {
    }

    public record Unbaked(BlockStateModel.Unbaked model, BlockStateModel.Unbaked liquid) implements CustomUnbakedModel {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                BlockStateModel.Unbaked.CODEC.fieldOf("model").forGetter(Unbaked::model),
                BlockStateModel.Unbaked.CODEC.fieldOf("liquid").forGetter(Unbaked::liquid)
        ).apply(i, Unbaked::new));

        @Override
        public CustomBlockModel bake(ModelBaker baker) {
            return new GobletBakedModel(this.model.bake(baker), this.liquid.bake(baker));
        }

        @Override
        public MapCodec<? extends CustomUnbakedModel> codec() {
            return CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            this.model.resolveDependencies(resolver);

            this.liquid.resolveDependencies(resolver);
        }
    }
}
