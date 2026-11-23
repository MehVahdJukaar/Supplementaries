package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.supplementaries.client.BlackboardTextureManager;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;


public class BlackboardItemRenderer implements SpecialModelRenderer<BlackboardData> {

    @Override
    public void submit(@Nullable BlackboardData data, PoseStack matrixStackIn, SubmitNodeCollector collector,
                       int combinedLightIn, int combinedOverlayIn, boolean hasFoil, int outlineColor) {
        if (data == null) return;
        matrixStackIn.pushPose();
        matrixStackIn.translate(0, 0, -0.34375);

        var blackboard = BlackboardTextureManager.getInstance(data);
        int lu = VertexUtil.lightU(combinedLightIn);
        int lv = VertexUtil.lightV(combinedLightIn);

        matrixStackIn.translate(0, 0, 0.6875);
        collector.submitCustomGeometry(matrixStackIn, blackboard.getRenderType(), (pose, builder) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);

            VertexUtil.addQuad(builder, ps, 0, 0, 1, 1, lu, lv);
        });

        matrixStackIn.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0, 0, 0.34375f));
        output.accept(new Vector3f(1, 1, 0.34375f));
    }

    @Override
    public BlackboardData extractArgument(ItemStack stack) {
        return stack.getOrDefault(ModComponents.BLACKBOARD.get(), BlackboardData.EMPTY);
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<BlackboardData> {

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<BlackboardData> bake(BakingContext context) {
            return new BlackboardItemRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
