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
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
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

public class FaucetBakedModel implements CustomBlockModel {

    private final BlockStateModel model;
    private final BlockStateModel liquid;

    private record Key(ResourceKey<SoftFluid> fluid, Integer color, BlockState state) {
    }

    public FaucetBakedModel(BlockStateModel model, BlockStateModel liquid) {
        this.model = model;
        this.liquid = liquid;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, @Nullable BlockState state, RandomSource random, ExtraModelData data) {
        emitter.emitAll(model, level, pos, state, random);
        ResourceKey<SoftFluid> fluidKey = data.get(ModBlockProperties.FLUID);
        ClientLevel clientLevel = Minecraft.getInstance().level;
        if (fluidKey != null && clientLevel != null) {
            SoftFluid fluid = SoftFluidRegistry.get(clientLevel.registryAccess()).getValue(fluidKey);
            if (fluid != null) {
                int color = ColorUtils.swapFormat(data.get(ModBlockProperties.FLUID_COLOR)) | (0xff000000);
                int col2 = (color & 0x00FFFFFF) | (40 << 24);
                TextureAtlasSprite sprite = RenderUtil.getBlockSprite(fluid.getFlowingTexture());

                for (BakedQuad q : CustomBlockModel.collectQuads(this.liquid, level, pos, state, random)) {
                    emitter.fromQuad(q)
                            .sprite(sprite)
                            .color(i -> {
                                if (i == 1 || i == 2) return col2;
                                return color;
                            })
                            .ambientOcclusion(false)
                            .lightEmission(fluid.getEmissivity())
                            .forceTranslucent(true)
                            .emit();
                }
            }
        }
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return model.particleMaterial().sprite();
    }

    @Override
    public @Nullable Object geometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, ExtraModelData data) {
        return new Key(data.get(ModBlockProperties.FLUID), data.get(ModBlockProperties.FLUID_COLOR), state);
    }

    public record Unbaked(BlockStateModel.Unbaked model, BlockStateModel.Unbaked liquid) implements CustomUnbakedModel {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                BlockStateModel.Unbaked.CODEC.fieldOf("model").forGetter(Unbaked::model),
                BlockStateModel.Unbaked.CODEC.fieldOf("liquid").forGetter(Unbaked::liquid)
        ).apply(i, Unbaked::new));

        @Override
        public CustomBlockModel bake(ModelBaker baker) {
            return new FaucetBakedModel(this.model.bake(baker), this.liquid.bake(baker));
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
