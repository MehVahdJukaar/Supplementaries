package net.mehvahdjukaar.supplementaries.client.renderers.items;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.fluids.client.SoftFluidColors;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.JarBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.items.components.SoftFluidTankView;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;


public class JarItemRenderer extends CageItemRenderer {

    private static final RandomSource RAND = RandomSource.createThreadLocalInstance();


    private static float getVisualHeight(float count, float maxHeight) {
        return maxHeight * count / (float) CommonConfigs.Functional.JAR_CAPACITY.get();
    }

    @Override
    public void submit(@Nullable Content content, PoseStack poseStack, SubmitNodeCollector collector,
                       int light, int overlay, boolean hasFoil, int outlineColor) {
        super.submit(content, poseStack, collector, light, overlay, hasFoil, outlineColor);
        if (content == null) return;

        if (content.fluid != null) {
            JarBlockTileRenderer.submitFluid(content.fluid, poseStack, collector, light);
        }

        JarBlockTileRenderer.submitCookies(content.cookies, poseStack, collector, light, overlay);
    }

    @Override
    public Content extractArgument(ItemStack stack) {
        Content c = super.extractArgument(stack);

        SoftFluidTankView fluidContent = stack.get(ModComponents.SOFT_FLUID_CONTENT.get());
        if (fluidContent != null && !fluidContent.isEmpty()) {
            int count = fluidContent.getCount();
            if (count != 0) {
                int color = SoftFluidColors.getCachedFlowingColor(fluidContent.getTankUnsafe(), Minecraft.getInstance().level, null);
                c.fluid = new JarBlockTileRenderer.Fluid(getVisualHeight(count, 1), color, 0, fluidContent.getFluid().getStillTexture());
            }
        }
        ItemContainerContents content = stack.get(DataComponents.CONTAINER);
        if (content != null) {
            RAND.setSeed(420);

            var items = content.nonEmptyItemCopyStream().iterator();
            JarBlockTileRenderer.extractCookies(Minecraft.getInstance().getItemModelResolver(), RAND,
                    () -> (items.hasNext() ? items.next() : ItemStack.EMPTY), c.cookies);
        }
        return c;
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Content> {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Content> bake(BakingContext context) {
            return new JarItemRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
