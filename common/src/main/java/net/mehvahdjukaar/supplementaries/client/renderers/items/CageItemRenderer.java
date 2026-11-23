package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.CageBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.JarBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.items.components.MobContainerView;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CageItemRenderer implements SpecialModelRenderer<CageItemRenderer.Content> {

    public static class Content {
        @Nullable
        public JarBlockTileRenderer.Fluid mobFluid;
        public int fishTexture;
        @Nullable
        public CageBlockTileRenderer.MobState mob;

        //jar only
        @Nullable
        public JarBlockTileRenderer.Fluid fluid;
        public final List<JarBlockTileRenderer.Cookie> cookies = new ArrayList<>();
    }

    @Override
    public void submit(@Nullable Content content, PoseStack poseStack, SubmitNodeCollector collector,
                       int light, int overlay, boolean hasFoil, int outlineColor) {
        if (content == null) return;
        if (content.mobFluid != null) {
            JarBlockTileRenderer.submitFluid(content.mobFluid, poseStack, collector, light);
        }
        if (content.fishTexture > 0) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.3125, 0.5);
            poseStack.mulPose(RotHlpr.YN45);
            poseStack.scale(1.5f, 1.5f, 1.5f);
            VertexModels.submitFish(poseStack, collector, 0, 0, content.fishTexture, light);
            poseStack.popPose();
        }
        if (content.mob != null) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(RotHlpr.Y180);
            poseStack.translate(-0.5, -0.5, -0.5);
            content.mob.state().lightCoords = light;
            CageBlockTileRenderer.submitMob(content.mob, poseStack, collector, new CameraRenderState());
            poseStack.popPose();
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0, 0, 0));
        output.accept(new Vector3f(1, 1, 1));
    }

    @Override
    public Content extractArgument(ItemStack stack) {
        Content content = new Content();
        MobContainerView mobContent = stack.get(ModComponents.MOB_HOLDER_CONTENT.get());
        if (mobContent != null) {
            Holder<SoftFluid> visualFluid = mobContent.getVisualFluid();
            if (visualFluid != null) {
                SoftFluid s = visualFluid.value();
                content.mobFluid = new JarBlockTileRenderer.Fluid(9 / 12f, s.getTintColor(), 0, s.getStillTexture());
            }
            content.fishTexture = mobContent.getFishTexture();

            var level = Minecraft.getInstance().level;
            // if (level == null) return;
            if (level == null) return content;
            Entity e = mobContent.getVisualEntity(level);
            if (e != null) {
                content.mob = CageBlockTileRenderer.extractMob(e, mobContent.getRenderScale(), -90, 1, 0);
            }
        }

        return content;
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Content> {

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Content> bake(BakingContext context) {
            return new CageItemRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
