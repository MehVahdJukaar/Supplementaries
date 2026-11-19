package net.mehvahdjukaar.supplementaries.client.cannon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.ModRenderTypes;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BallisticTrajectory;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ShootingMode;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.integration.SableCompatClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import static net.mehvahdjukaar.supplementaries.client.cannon.CannonController.*;

public class CannonTrajectoryRenderer {


    public static void submit(CannonBlockTile tile, PoseStack poseStack, SubmitNodeCollector collector,
                              Vec3 camPos, float partialTicks) {
        if (cannon != tile) return;
        if (hit == null || trajectory == null || !showsTrajectory) return;

        boolean rendersRed = !tile.readyToFire();

        Minecraft mc = Minecraft.getInstance();
        boolean debug = PlatHelper.isDev() || !mc.showOnlyReducedInfo() && mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES);

        //trajectory and hit are both in the cannon's own space, so the block lookup has to stay there too
        Vec3 localPos = cannon.getGlobalPosition(partialTicks);
        Quaternionf localOrientation = tile.getLocalOrientation(partialTicks);
        float localYaw = EntityAngles.fromQuaternion(localOrientation).yawRad();
        boolean hitAir = shootingMode == ShootingMode.STRAIGHT || trajectory.miss() ||
                mc.level.getBlockState(trajectory.getHitPos(localPos, localYaw)).isAir();

        //gravity is world aligned so the parabola gets drawn in world space, not in the sublevel's tilted one
        var world = SableCompatClient.projectOutOfSubLevel(tile, localPos, localOrientation, partialTicks);
        boolean onSubLevel = world.onSubLevel();
        float yaw = EntityAngles.fromQuaternion(world.orientation()).yawRad();

        poseStack.pushPose();
        if (onSubLevel) resetPoseToWorld(poseStack, world.pos(), camPos);
        //rotate so we can work in 2d. yaw is entity like so its inverted
        poseStack.mulPose(Axis.YP.rotation(-yaw));

        submitArrows(poseStack, collector, trajectory, hitAir, rendersRed);

        poseStack.popPose();

        if (!hitAir && hit instanceof BlockHitResult bh) {
            if (bh.getDirection() == Direction.UP) {
                poseStack.pushPose();
                if (onSubLevel) resetPoseToWorld(poseStack, world.pos(), camPos);
                submitTargetCircle(poseStack, collector, rendersRed, trajectory.getHitLocation(Vec3.ZERO, yaw));
                poseStack.popPose();
            }
        }

        if (!hitAir && debug && hit instanceof BlockHitResult bh) {
            //TODO: multiply by inverse rot
            //poseStack.mulPose(Axis.YP.rotationDegrees(-cannon.getCannonGlobalYawOffset(partialTicks)));
            Gizmos.cuboid(new AABB(bh.getBlockPos()).inflate(0.01), GizmoStyle.stroke(0xffff0000));
        }
    }

    private static void resetPoseToWorld(PoseStack poseStack, Vec3 cannonPos, Vec3 camPos) {
        poseStack.last().pose().identity();
        poseStack.last().normal().identity();
        poseStack.translate(cannonPos.x - camPos.x, cannonPos.y - camPos.y, cannonPos.z - camPos.z);
    }

    private static void submitTargetCircle(PoseStack poseStack, SubmitNodeCollector collector,
                                           boolean red, Vec3 targetPos) {
        poseStack.pushPose();

        SpriteId circleMaterial = (red ? ModMaterials.CANNON_TARGET_RED_MATERIAL : ModMaterials.CANNON_TARGET_MATERIAL);
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(circleMaterial);

        poseStack.translate(targetPos.x, targetPos.y + 0.05, targetPos.z);

        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        int lu = 240;
        int lv = 240;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(sprite.atlasLocation()), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            VertexUtil.addQuad(sprite.wrap(buffer), ps, -2f, -2f, 2f, 2f, lu, lv);
        });
        poseStack.popPose();
    }

    private static void submitArrows(PoseStack poseStack, SubmitNodeCollector collector,
                                     BallisticTrajectory trajectory, boolean hitAir, boolean red) {
        collector.submitCustomGeometry(poseStack, red ? ModRenderTypes.CANNON_TRAJECTORY_RED : ModRenderTypes.CANNON_TRAJECTORY,
                (pose, consumer) -> renderArrows(pose.pose(), consumer, trajectory, hitAir));
    }

    private static void renderArrows(Matrix4f matrix, VertexConsumer consumer,
                                     BallisticTrajectory trajectory, boolean hitAir) {

        float finalTime = (float) trajectory.finalTime();
        finalTime = Math.clamp(finalTime, 1, 100000);

        float scale = 1;
        float size = 2.5f / 16f * scale;
        //use triangle strips instead?
        float py = 0;
        float px = 0;
        float scrollAmount = -(System.currentTimeMillis() % 1000) / 1000f;
        float step = finalTime / (int) finalTime;
        float maxT = finalTime + (hitAir ? 0 : step);
        for (float segmentTime = step; segmentTime < maxT; segmentTime += step) {

            float textureStart = scrollAmount % 1;
            consumer.addVertex(matrix, -size, py, px)
                    .setColor(1, 1, 1, 1.0F)
                    .setLight(LightCoordsUtil.FULL_BRIGHT)
                    .setUv(0, textureStart);
            consumer.addVertex(matrix, size, py, px)
                    .setColor(1, 1, 1, 1.0F)
                    .setLight(LightCoordsUtil.FULL_BRIGHT)
                    .setUv(5 / 16f, textureStart);

            double ny = trajectory.getY(segmentTime);
            double nx = trajectory.getX(segmentTime);

            float dis = (float) (Mth.length(nx - px, ny - py)) / scale;
            float textEnd = textureStart + dis;

            scrollAmount += dis;
            py = (float) ny;
            px = (float) nx;

            int alpha = (segmentTime + step >= maxT) ? 0 : 1;
            consumer.addVertex(matrix, size, py, px)
                    .setColor(1, 1, 1f, alpha)
                    .setLight(LightCoordsUtil.FULL_BRIGHT)
                    .setUv(5 / 16f, textEnd);
            consumer.addVertex(matrix, -size, py, px)
                    .setColor(1, 1, 1f, alpha)
                    .setLight(LightCoordsUtil.FULL_BRIGHT)
                    .setUv(0, textEnd);
        }
    }
}
