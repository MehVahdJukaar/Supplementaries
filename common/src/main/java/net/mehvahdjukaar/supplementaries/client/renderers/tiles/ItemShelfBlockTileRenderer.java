package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.common.block.tiles.ItemShelfBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


public class ItemShelfBlockTileRenderer implements BlockEntityRenderer<ItemShelfBlockTile, ItemShelfBlockTileRenderer.State> {
    protected final ItemModelResolver itemModelResolver;

    public ItemShelfBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float yaw;
        @Nullable
        public Component name;
    }

    protected boolean canRenderName(ItemShelfBlockTile tile, Vec3 cameraPos) {
        if (Minecraft.renderNames() && tile.getItem(0).has(DataComponents.CUSTOM_NAME)) {
            double d0 = cameraPos.distanceToSqr(tile.getBlockPos().getCenter());
            return d0 < 16;
        }
        return false;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ItemShelfBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.yaw = tile.getYaw();
        state.name = this.canRenderName(tile, cameraPos) ? tile.getItem(0).getHoverName() : null;

        ItemStack stack = tile.getDisplayedItem();
        if (MiscUtils.getFestivity().isAprilsFool()) stack = new ItemStack(Items.SALMON);
        itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null,
                (int) tile.getBlockPos().asLong());
    }

    @Override
    public void submit(State state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;

        matrixStackIn.pushPose();
        matrixStackIn.translate(0.5, 0.5, 0.5);
        //matrixStackIn.pushPose();
        //PedestalBlockTileRenderer.submitName(state.name, 0.625f, matrixStackIn, collector, state.lightCoords, camera);
        //matrixStackIn.popPose();
        matrixStackIn.scale(0.5f, 0.5f, 0.5f);
        float yaw = state.yaw;
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(yaw));
        matrixStackIn.translate(0, 0, 0.8125);

        if (state.name != null) {
            matrixStackIn.pushPose();
            matrixStackIn.mulPose(Axis.YP.rotationDegrees(-yaw));

            PedestalBlockTileRenderer.submitName(state.name, 0.625F, matrixStackIn, collector, state.lightCoords, camera);
            matrixStackIn.popPose();
        }

        if (state.item.usesBlockLight() && ClientConfigs.Blocks.SHELF_TRANSLATE.get())
            matrixStackIn.translate(0, -0.25, 0);

        state.item.submit(matrixStackIn, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);


        matrixStackIn.popPose();
    }

}
