package net.mehvahdjukaar.supplementaries.client.renderers.tiles;


import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BellowsBlockTile;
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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


public class BellowsBlockTileRenderer implements BlockEntityRenderer<BellowsBlockTile, BellowsBlockTileRenderer.State> {
    private final SpriteGetter sprites;
    private final ModelPart center;
    private final ModelPart top;
    private final ModelPart leather;

    public BellowsBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        ModelPart model = context.bakeLayer(ClientRegistry.BELLOWS_MODEL);
        this.center = model.getChild("center");
        this.leather = model.getChild("leather");
        this.top = model.getChild("top");
    }

    public static LayerDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("center", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.0F, -2.0F, -8.0F, 4.0F, 1.0F, 1.0F)
                        .texOffs(0, 2)
                        .addBox(-2.0F, 1.0F, -8.0F, 4.0F, 1.0F, 1.0F)
                        .texOffs(0, 19)
                        .addBox(-8.0F, -1.0F, -8.0F, 16.0F, 2.0F, 16.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("top", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, 5.0F, -8.0F, 16.0F, 3.0F, 16.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("leather", CubeListBuilder.create()
                        .texOffs(0, 37)
                        .addBox(-7.0F, -5.0F, -7.0F, 14.0F, 10.0F, 14.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    public static class State extends BlockEntityRenderState {
        public Direction dir = Direction.NORTH;
        public float height;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BellowsBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);

        state.dir = tile.getDirection();
        state.height = tile.getHeight(partialTicks);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        TextureAtlasSprite sprite = sprites.get(ModMaterials.BELLOWS_MATERIAL);
        RenderType rt = RenderTypes.entitySolid(sprite.atlasLocation());
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        float dh = state.height;

        poseStack.pushPose();

        poseStack.translate(0.5, 0.5, 0.5);

        poseStack.mulPose(RotHlpr.rot(state.dir));
        poseStack.scale(-1, -1, 1);

        collector.submitModelPart(center, poseStack, rt, light, overlay, sprite);


        poseStack.pushPose();

        poseStack.translate(0, -1 + (3 / 16d) - dh, 0);

        collector.submitModelPart(top, poseStack, rt, light, overlay, sprite);

        poseStack.popPose();

        poseStack.pushPose();

        poseStack.translate(0, dh, 0);

        collector.submitModelPart(top, poseStack, rt, light, overlay, sprite);

        poseStack.popPose();

        float j = 3.2f;

        poseStack.scale(1, 1 + j * dh, 1);

        collector.submitModelPart(leather, poseStack, rt, light, overlay, sprite);

        poseStack.popPose();
    }
}
