package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonRiderRenderer;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonTrajectoryRenderer;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CannonBlockTileRenderer implements BlockEntityRenderer<CannonBlockTile, CannonBlockTileRenderer.State> {

    private final CannonModel model;
    private final SpriteGetter sprites;

    public CannonBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new CannonModel(context.bakeLayer(ClientRegistry.CANNON_MODEL));
        this.sprites = context.sprites();
    }


    public record Anim(Quaternionf baseRot, Quaternionf headRot, float yaw, float pitch,
                       float cooldown, float firing, SpriteId material) {
    }


    public static class CannonModel extends Model<Anim> {

        private final ModelPart head;
        private final ModelPart legs;
        private final ModelPart pivot;

        public CannonModel(ModelPart root) {
            super(root, RenderTypes::entityCutout);
            this.legs = root.getChild("legs");
            this.pivot = legs.getChild("head_pivot");
            this.head = pivot.getChild("head");
        }

        @Override
        public void setupAnim(Anim anim) {
            super.setupAnim(anim);
            legs.yRot = -anim.yaw;

            pivot.xRot = anim.pitch;

            // cannon can't roll
            pivot.zRot = 0;
            // model is built facing backwards
            head.yRot = Mth.PI;

            //write equation of sawtooth wave with same period as that sine wave
            float squish = MthUtils.asymmetricTriangleWave(1 - anim.cooldown, 0.01f, 0.15f) * 0.2f;

            float wobble = Mth.sin(anim.firing * 20f * (float) Math.PI) * 0.005f;
            float scale = wobble + 1f + squish * 0.7f;
            head.xScale = scale;
            head.yScale = scale;

            head.zScale = 1 - squish;
            head.z = 1 - squish * 5.675f;
        }
    }

    public static class State extends BlockEntityRenderState {

        public Anim anim;
        @Nullable
        public CannonBlockTile trajectoryTile;
        public float partialTick;
        @Nullable
        public AvatarRenderState rider;
        public boolean hidden;
    }

    public static Anim extractAnim(CannonBlockTile tile, float partialTick) {
        // Base rotation (block orientation)
        Quaternionf cannonBaseRot =
                tile.getBlockState()
                        .getValue(CannonBlock.FACING)
                        .getOpposite()
                        .getRotation();

        // Head local rot
        Quaternionf cannonHeadRot = tile.getLocalOrientation(partialTick);

        // Compute head rotation relative to base
        Quaternionf localRot = new Quaternionf(cannonBaseRot)
                .invert()
                .mul(cannonHeadRot);

        EntityAngles angles = EntityAngles.fromQuaternion(localRot);

        // texture state, matching bedrock: igniting > loaded (gunpowder) > default
        SpriteId material = tile.isFiring() ? ModMaterials.CANNON_LIT_MATERIAL
                : (!tile.getFuel().isEmpty() ? ModMaterials.CANNON_LOADED_MATERIAL : ModMaterials.CANNON_MATERIAL);

        return new Anim(cannonBaseRot, cannonHeadRot, angles.yawRad(), angles.pitchRad(),
                tile.getCooldownAnimation(partialTick), tile.getFiringAnimation(partialTick), material);
    }

    public static void submitCannonModel(CannonModel model, SpriteGetter sprites, Anim anim, PoseStack poseStack,
                                         SubmitNodeCollector collector, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        // Move into base space
        poseStack.mulPose(anim.baseRot);

        TextureAtlasSprite sprite = sprites.get(anim.material);
        collector.submitModel(model, anim, poseStack, RenderTypes.entityCutout(sprite.atlasLocation()), packedLight, packedOverlay,
                -1, sprite, 0, null);
        poseStack.popPose();
    }

    public static LayerDefinition createMesh() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition legs = partdefinition.addOrReplaceChild("legs", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(6.0F, -4.0F, -3.0F, 2.0F, 10.0F, 6.0F)
                        .texOffs(48, 0).addBox(-8.0F, -4.0F, -3.0F, 2.0F, 10.0F, 6.0F),
                PartPose.ZERO);

        PartDefinition head = legs.addOrReplaceChild("head_pivot", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, -0.1745F, 0.0F, 0.0F));

        head.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-6.0F, -6.0F, -6.5F, 12.0F, 12.0F, 6.0F)
                        .texOffs(0, 18).addBox(-6.0F, -6.0F, -6.5F, 12.0F, 12.0F, 13.0F, new CubeDeformation(-0.3125F)),
                PartPose.ZERO);

        partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, 6.0F, -8.0F, 16.0F, 2.0F, 16.0F),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 64, 64);
    }


    @VirtualOverride("neoforge")
    public AABB getRenderBoundingBox(CannonBlockTile tile) {
        return new AABB(tile.getBlockPos()).inflate(0.2);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CannonBlockTile tile, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPos, breakProgress);
        state.anim = extractAnim(tile, partialTick);
        state.trajectoryTile = CannonController.isControlling(tile) ? tile : null;
        state.partialTick = partialTick;
        state.rider = tile.hasRider() ? CannonRiderRenderer.extractRider(tile, partialTick) : null;
        state.hidden = CannonController.hidesCannon(tile);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.hidden) return;
        if (Minecraft.getInstance().debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES)) {
            Vector3f forward = new Vector3f(0, 0, 2).rotate(state.anim.headRot());
            Vec3 center = state.blockPos.getCenter();
            Gizmos.arrow(center, center.add(forward.x, forward.y, forward.z), 0xff00ffff);
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        if (state.trajectoryTile != null) {
            CannonTrajectoryRenderer.submit(state.trajectoryTile, poseStack, collector, camera.pos, state.partialTick);
        }

        submitCannonModel(model, sprites, state.anim, poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.rider != null) {
            poseStack.pushPose();
            poseStack.mulPose(state.anim.baseRot());

            model.setupAnim(state.anim);
            model.legs.translateAndRotate(poseStack);
            model.pivot.translateAndRotate(poseStack);
            CannonRiderRenderer.submitRider(state.rider, poseStack, collector, camera, state.lightCoords);
            poseStack.popPose();
        }
        poseStack.popPose();

    }
}
