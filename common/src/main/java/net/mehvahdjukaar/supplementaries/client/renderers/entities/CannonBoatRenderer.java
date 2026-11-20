package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonTrajectoryRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.CannonBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.boat.RaftModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;

//AbstractBoatRenderer only does one texture per renderer
public class CannonBoatRenderer extends EntityRenderer<CannonBoatEntity, CannonBoatRenderer.State> {

    private final Map<WoodType, Identifier> textures;
    private final EntityModel<BoatRenderState> boatModel;
    private final EntityModel<BoatRenderState> raftModel;
    private final Model.Simple waterPatchModel;
    private final CannonBlockTileRenderer.CannonModel cannonModel;
    private final SpriteGetter sprites;
    private final ItemModelResolver itemModelResolver;

    public CannonBoatRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8F;
        this.textures = WoodTypeRegistry.INSTANCE.getValues().stream().collect(ImmutableMap.toImmutableMap((e) -> e,
                (t) -> t.isVanilla() ? Identifier.withDefaultNamespace("textures/entity/boat/" + t.getId().getPath() + ".png") :
                        Supplementaries.res("textures/entity/cannon_boat/" + t.getTexturePath() + ".png")));
        this.boatModel = new BoatModel(context.bakeLayer(ModelLayers.OAK_BOAT));
        this.raftModel = new RaftModel(context.bakeLayer(ModelLayers.BAMBOO_RAFT));
        this.waterPatchModel = new Model.Simple(context.bakeLayer(ModelLayers.BOAT_WATER_PATCH), t -> RenderTypes.waterMask());
        this.cannonModel = new CannonBlockTileRenderer.CannonModel(context.bakeLayer(ClientRegistry.CANNON_MODEL));
        this.sprites = context.getSprites();
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CannonBoatEntity boat, State state, float partialTicks) {
        super.extractRenderState(boat, state, partialTicks);
        state.yRot = boat.getYRot(partialTicks);
        state.hurtTime = boat.getHurtTime() - partialTicks;
        state.hurtDir = boat.getHurtDir();
        state.damageTime = Math.max(boat.getDamage() - partialTicks, 0.0F);
        state.bubbleAngle = boat.getBubbleAngle(partialTicks);
        state.isUnderWater = boat.isUnderWater();
        state.rowingTimeLeft = boat.getRowingTime(0, partialTicks);
        state.rowingTimeRight = boat.getRowingTime(1, partialTicks);

        WoodType woodType = boat.getWoodType();
        state.texture = textures.get(woodType);
        state.isRaft = woodType.isVanilla() && woodType.isBambooLike();
        this.itemModelResolver.updateForNonLiving(state.banner, boat.getBannerItem(), ItemDisplayContext.GROUND, boat);

        CannonBlockTile cannon = boat.getInternalCannon();
        state.cannonOffset = boat.getCannonOffset();
        state.cannonAnim = CannonBlockTileRenderer.extractAnim(cannon, partialTicks);
        state.trajectoryTile = CannonController.isControlling(cannon) ? cannon : null;
        state.partialTick = partialTicks;

        Minecraft mc = Minecraft.getInstance();
        if (PlatHelper.isDev() || mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES)) {
            Vec3 worldPos = cannon.getGlobalPosition(1).add(0, 0.5, 0);
            Gizmos.line(worldPos, worldPos.add(0, 1, 0), 0xff00aa33);

            Quaternionf rot = cannon.getReferenceFrame().getRotation(1);
            Vector3f v = rot.transform(new Vector3f(0, 0, 1));
            Gizmos.line(worldPos, worldPos.add(v.x, v.y, v.z), 0xffaa0033);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();

        //same as boat
        poseStack.translate(0.0F, 0.375F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
        float hurt = state.hurtTime;
        if (hurt > 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * state.damageTime / 10.0F * state.hurtDir));
        }

        poseStack.pushPose();
        if (!state.isUnderWater && !Mth.equal(state.bubbleAngle, 0.0F)) {
            poseStack.mulPose(new Quaternionf().setAngleAxis(state.bubbleAngle * (float) (Math.PI / 180.0), 1.0F, 0.0F, 1.0F));
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        collector.submitModel(state.isRaft ? raftModel : boatModel, state, poseStack, state.texture, state.lightCoords,
                OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        if (!state.isRaft && !state.isUnderWater) {
            collector.submitModel(this.waterPatchModel, Unit.INSTANCE, poseStack, state.texture, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        }
        poseStack.popPose();

        poseStack.translate(0.0F, -0.375F, 0.0F);

        poseStack.pushPose();
        poseStack.translate(0, 10 / 16f, 0);
        poseStack.scale(4, 4, 4);
        poseStack.mulPose(RotHlpr.Y180);
        state.banner.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();


        poseStack.pushPose();
        Vec3 offset = state.cannonOffset;
        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.mulPose(RotHlpr.Y180);

        CannonBlockTileRenderer.submitCannonModel(cannonModel, sprites, state.cannonAnim, poseStack, collector,
                state.lightCoords, OverlayTexture.NO_OVERLAY);
        if (state.trajectoryTile != null) {
            CannonTrajectoryRenderer.submit(state.trajectoryTile, poseStack, collector, camera.pos, state.partialTick);
        }

        poseStack.popPose();

        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

    public static class State extends BoatRenderState {
        public Identifier texture;
        public boolean isRaft;
        public final ItemStackRenderState banner = new ItemStackRenderState();
        public Vec3 cannonOffset = Vec3.ZERO;
        public CannonBlockTileRenderer.Anim cannonAnim;
        @Nullable
        public CannonBlockTile trajectoryTile;
        public float partialTick;
    }

}
