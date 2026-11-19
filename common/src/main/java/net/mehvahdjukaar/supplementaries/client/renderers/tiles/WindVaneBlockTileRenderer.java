package net.mehvahdjukaar.supplementaries.client.renderers.tiles;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.tiles.WindVaneBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


public class WindVaneBlockTileRenderer implements BlockEntityRenderer<WindVaneBlockTile, WindVaneBlockTileRenderer.State> {

    private final ModelPart model;
    private final SpriteGetter sprites;

    public WindVaneBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.model = context.bakeLayer(ClientRegistry.WIND_VANE_MODEL);
    }

    public static LayerDefinition createMesh() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("chicken",
                CubeListBuilder.create().texOffs(0, -11)
                        .addBox(0.0F, -8.0F, -5.5F, 0.0F, 11.0F, 11.0F),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    public static class State extends BlockEntityRenderState {

        public float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WindVaneBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.yaw = tile.getYaw(partialTicks);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.scale(1, -1, -1);

        //part is shared and submits are deferred, cant touch yRot here
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        collector.submitModelPart(model, poseStack, ModMaterials.WIND_VANE_MATERIAL.renderType(RenderTypes::entityCutout),
                state.lightCoords, OverlayTexture.NO_OVERLAY, sprites.get(ModMaterials.WIND_VANE_MATERIAL));

        //  collector.submitModelPart(model, poseStack, ModMaterials.WIND_VANE_MATERIAL.renderType(RenderTypes::entityCutoutNoCull), state.lightCoords, OverlayTexture.NO_OVERLAY, sprites.get(ModMaterials.WIND_VANE_MATERIAL));
        poseStack.popPose();

    }
}