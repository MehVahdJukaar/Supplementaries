package net.mehvahdjukaar.supplementaries.client.cannon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonFlight;
import net.mehvahdjukaar.supplementaries.common.entities.ICannonRider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CannonRiderRenderer {

    private static final float HEAD_PIVOT_HEIGHT = 1.5f + 0.25f;

    public static final ExtraEntityRenderDataKey<Boolean> IN_CANNON = ExtraEntityRenderDataKey.create(Supplementaries.res("in_cannon"));
    public static final ExtraEntityRenderDataKey<Boolean> FROM_CANNON = ExtraEntityRenderDataKey.create(Supplementaries.res("rendering_from_cannon"));
    public static final ExtraEntityRenderDataKey<Vec3> FLIGHT_VELOCITY = ExtraEntityRenderDataKey.create(Supplementaries.res("cannon_flight_velocity"));

    @Nullable
    public static Boolean extractInCannon(Avatar avatar, AvatarRenderState state, float partialTicks) {
        return avatar instanceof Player p && CannonBlockTile.riddenBy(p) != null ? true : null;
    }

    @Nullable
    public static Vec3 extractFlightVelocity(Avatar avatar, AvatarRenderState state, float partialTick) {
        if (!(avatar instanceof ICannonRider rider)) return null;
        CannonFlight flight = rider.supplementaries$getCannonFlight();
        return flight.isFlying() ? flight.getVelocity(partialTick) : null;
    }

    public static boolean isRenderingFromInsideCannon(EntityRenderState state) {
        return FROM_CANNON.get(state) != null;
    }

    public static boolean isHiddenInCannon(EntityRenderState state) {
        return (IN_CANNON.get(state) != null) && !isRenderingFromInsideCannon(state);
    }

    @Nullable
    public static AvatarRenderState extractRider(CannonBlockTile cannon, float partialTick) {
        Player rider = cannon.getRider();
        if (rider == null || rider.isInvisible()) return null;
        EntityRenderState s = Minecraft.getInstance().getEntityRenderDispatcher()
                .getRenderer(rider).createRenderState(rider, partialTick);
        if (!(s instanceof AvatarRenderState state)) return null;

        //head is drawn looking down the barrel no matter where the player looks
        state.yRot = 0;
        state.xRot = 0;
        state.nameTag = null;
        state.chestEquipment = ItemStack.EMPTY;
        state.legsEquipment = ItemStack.EMPTY;
        state.feetEquipment = ItemStack.EMPTY;
        FROM_CANNON.set(state, true);
        return state;
    }

    public static void submitRider(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                                   CameraRenderState camera, int packedLight) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        state.lightCoords = packedLight;
        poseStack.pushPose();
        poseStack.translate(0, -2 / 16f, 6.5f / 16f);
        //cannon space has y pointing down (block base rotation), flip it back or the head renders upside down
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.translate(0, -HEAD_PIVOT_HEIGHT, 0);

        dispatcher.getRenderer(state).submit(state, poseStack, collector, camera);
        poseStack.popPose();
    }
}
