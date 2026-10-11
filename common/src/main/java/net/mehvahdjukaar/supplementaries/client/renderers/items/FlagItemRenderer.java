package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.FlagBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.items.FlagItem;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public class FlagItemRenderer implements SpecialModelRenderer<FlagItemRenderer.Flag> {

    private final BlockState state = ModRegistry.FLAGS.get(DyeColor.BLACK).get().defaultBlockState();
    private final FlagBlockTileRenderer.FlagBannerModel bannerModel;
    private final SpriteGetter sprites;


    private final boolean held;

    public FlagItemRenderer(BakingContext context, boolean held) {
        this.held = held;
        this.bannerModel = new FlagBlockTileRenderer.FlagBannerModel(context.entityModelSet().bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
        sprites = context.sprites();
    }

    public record Flag(BannerPatternLayers patterns, DyeColor color) {
    }

    @Override
    public void submit(@Nullable Flag flag, PoseStack matrixStackIn, SubmitNodeCollector collector,
                       int combinedLightIn, int combinedOverlayIn, boolean hasFoil, int outlineColor) {
        if (flag == null) {
            return;
        }
        matrixStackIn.pushPose();
        matrixStackIn.translate(-0.71875, 0, 0);
        if (this.held) {
            matrixStackIn.translate(0.5, 0, 0.5);
            matrixStackIn.scale(2, 2, 2);
            matrixStackIn.translate(-0.5, -0.4, -0.5);
            RenderUtil.submitBlockModel(matrixStackIn, collector, RenderUtil.getBlockModel(state), null, null, state,
                    RandomSource.create(), true, combinedLightIn, combinedOverlayIn);
            matrixStackIn.translate(0, 1, 0);
        }
        RenderUtil.submitBlockModel(matrixStackIn, collector, RenderUtil.getBlockModel(state), null, null, state,
                RandomSource.create(), true, combinedLightIn, combinedOverlayIn);
        matrixStackIn.translate(0.5 + 0.0625, 0, 0.5);
        matrixStackIn.mulPose(RotHlpr.Y90);
        if (ClientConfigs.Blocks.FLAG_BANNER.get()) {
            FlagBlockTileRenderer.submitBanner(bannerModel, sprites, 0, matrixStackIn, collector, combinedLightIn,
                    combinedOverlayIn, flag.patterns, flag.color);
        } else {
            FlagBlockTileRenderer.submitPatterns(sprites, matrixStackIn, collector, flag.patterns, combinedLightIn,
                    flag.color);
        }
        matrixStackIn.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(-0.71875f, 0, 0));
        output.accept(new Vector3f(1, 1, 1));
    }

    @Nullable
    @Override
    public Flag extractArgument(ItemStack stack) {
        BannerPatternLayers patterns = stack.get(DataComponents.BANNER_PATTERNS);
        if (patterns != null && stack.getItem() instanceof FlagItem fi) {
            return new Flag(patterns, fi.getColor());
        }
        return null;
    }

    public record Unbaked(boolean held) implements SpecialModelRenderer.Unbaked<Flag> {

        public static final MapCodec<Unbaked> CODEC = Codec.BOOL.optionalFieldOf("held", false)
                .xmap(Unbaked::new, Unbaked::held);

        @Override
        public SpecialModelRenderer<Flag> bake(BakingContext context) {
            return new FlagItemRenderer(context, this.held);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
