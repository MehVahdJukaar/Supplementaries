package net.mehvahdjukaar.supplementaries.client.renderers.tiles;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BuntingBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;


public class BuntingBlockTileRenderer implements BlockEntityRenderer<BuntingBlockTile, BuntingBlockTileRenderer.State> {

    private static ModelPart MODEL;
    private static ModelPart FLAG;
    private static ModelPart BOX;

    private final SpriteGetter sprites;

    public BuntingBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        MODEL = context.bakeLayer(ClientRegistry.BUNTING_MODEL);
        FLAG = MODEL.getChild("flag");
        BOX = MODEL.getChild("box");
        BOX.xScale = 1F;

        BOX.yScale = 1.1F;
        BOX.zScale = 1.1F;
    }

    public static class State extends BlockEntityRenderState {
        public final DyeColor[] colors = new DyeColor[4];
        public final float[] sway = new float[4];
    }

    public static void renderBunting(DyeColor color, Direction dir, PoseStack poseStack, VertexConsumer vertexConsumer,
                                     int combinedLightIn, int combinedOverlayIn) {
        poseStack.pushPose();

        poseStack.mulPose(RotHlpr.rot(dir));
        poseStack.translate(0, 0, -0.25);
        poseStack.scale(1, -1, -1);

        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(ModMaterials.BUNTING_MATERIAL.get(color));
        MODEL.render(poseStack, sprite.wrap(vertexConsumer), combinedLightIn, combinedOverlayIn);
        poseStack.popPose();
    }

    public static LayerDefinition createMesh() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("flag", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, 0, 0.0F, 7.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2F, 0.0F, 0.0F, -1.5708F, 0.0F));

        partdefinition.addOrReplaceChild("box", CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-4F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 32, 16);
    }

    @VirtualOverride("neoforge")
    public AABB getRenderBoundingBox(BuntingBlockTile tile) {
        if (WindHelper.hasWind()) {
            return new AABB(tile.getBlockPos()).inflate(0.5, 0, 0.5);
        }
        return new AABB(tile.getBlockPos());
    }

    @Override
    public boolean shouldRender(BuntingBlockTile blockEntity, Vec3 cameraPos) {
        return blockEntity.shouldRenderFancy();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BuntingBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        BlockPos pos = tile.getBlockPos();
        long l = tile.getLevel().getGameTime();
        Vec3 wind = WindHelper.getWind(tile.getLevel(), pos.getCenter());
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int i = d.get2DDataValue();
            DyeColor color = tile.getBunting(d);
            state.colors[i] = color;
            if (color == null) continue;

            var step = d.step().mul(0.25f);
            float h = ((float) Math.floorMod((long) (
                    (pos.getX() + step.x) * 7 +
                            (pos.getY() + step.y) * 9 +
                            (pos.getZ() + step.z) * 13) + l, 100L)
                    + partialTicks) / 100.0f;

            int s = d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : -1;
            state.sway[i] = s * 0.01F * Mth.cos(6.2831855F * h) * 3.1415927F;
            Vector3f swayDir = RotHlpr.rot(d).transform(new Vector3f(-1, 0, 0));
            double push = wind.x * swayDir.x + wind.z * swayDir.z;
            state.sway[i] = state.sway[i] * (1 + 8 * (float) wind.horizontalDistance()) + (float) Math.atan(push * 1.5);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        int light = state.lightCoords;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int i = d.get2DDataValue();
            DyeColor color = state.colors[i];
            if (color == null) continue;

            TextureAtlasSprite sprite = sprites.get(ModMaterials.BUNTING_MATERIAL.get(color));
            var rt = RenderTypes.entityCutout(sprite.atlasLocation());

            poseStack.pushPose();
            poseStack.mulPose(RotHlpr.rot(d));
            poseStack.translate(0, 0, -0.25);
            poseStack.scale(1, -1, -1);

            collector.submitModelPart(BOX, poseStack, rt, light, OverlayTexture.NO_OVERLAY, sprite);

            //same as setting FLAG.zRot
            poseStack.translate(0, -2 / 16f, 0);
            poseStack.mulPose(Axis.ZP.rotation(state.sway[i]));
            poseStack.translate(0, 2 / 16f, 0);
            collector.submitModelPart(FLAG, poseStack, rt, light, OverlayTexture.NO_OVERLAY, sprite);

            poseStack.popPose();
        }
        poseStack.popPose();
    }

}
