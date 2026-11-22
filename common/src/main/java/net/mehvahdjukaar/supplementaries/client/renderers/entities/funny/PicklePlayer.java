package net.mehvahdjukaar.supplementaries.client.renderers.entities.funny;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.network.PicklePacket;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

//shh, go away don't look here
public class PicklePlayer {

    private static final PickleData.PickleValues JARMAN_VALUES = new PickleData.PickleValues();
    private static boolean jarvis = false;

    public static boolean onChatEvent(String m) {
        UUID id = Minecraft.getInstance().player.getUUID();
        if (m.startsWith("/jarman")) {
            jarvis = !jarvis;
            if (jarvis) {
                MiscUtils.displayClientMessage(Minecraft.getInstance().player,
                        Component.literal("I am Jarman"), true);
            }
            return true;
        }
        boolean jar = m.startsWith("/jar");
        if (PickleData.isDev(id, jar)) {
            boolean pick = m.startsWith("/pickle");
            if (pick || jar) {
                boolean turnOn = !PickleData.isActive(id);

                if (turnOn && pick) {
                    MiscUtils.displayClientMessage(Minecraft.getInstance().player,
                            Component.literal("I turned myself into a pickle!"), true);
                }
                PickleData.set(id, turnOn, jar);
                NetworkHelper.sendToServer(new PicklePacket(id, turnOn, jar));
                return true;
            }
        }
        return false;
    }

    public static final ExtraEntityRenderDataKey<RenderData> RENDER_DATA = ExtraEntityRenderDataKey.create(Supplementaries.res("pickle"));

    @Nullable
    public static RenderData getRenderData(EntityRenderState state) {
        return RENDER_DATA.get(state);
    }

    public static boolean hasJarHead(AvatarRenderState state) {
        RenderData data = getRenderData(state);
        return data != null && data.mode() == Mode.JAR_HEAD;
    }


    @Nullable
    public static RenderData extractRenderData(Avatar avatar, AvatarRenderState state, float partialTicks) {
        if (!(avatar instanceof Player player)) return null;
        PickleData.PickleValues values = PickleData.get(player.getUUID());
        Mode mode;
        if (values.isOn() && !values.isJar()) mode = Mode.PICKLE;
        else if (jarvis && player == Minecraft.getInstance().player) {
            mode = Mode.JARMAN;
            values = JARMAN_VALUES;
        } else if (values.isOn()) mode = Mode.JAR_HEAD;
        else return null;

        boolean crouching = state.isCrouching;
        if (crouching && !values.wasCrouching) values.crouchYRot = -player.getDirection().toYRot();
        values.wasCrouching = crouching;

        if (mode == Mode.PICKLE) {
            state.shadowPieces.clear();
            state.shadowRadius = 0;
        }

        float jarYRot = 0;
        float jarXRot = 0;
        if (mode == Mode.JAR_HEAD) {
            float headYRot = state.yRot * Mth.DEG_TO_RAD;
            float headXRot = state.xRot * Mth.DEG_TO_RAD;
            float lookYRot = state.bodyRot * Mth.DEG_TO_RAD + headYRot;
            float viscosity = 0.17f * Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();

            values.jarHeadYRot = Mth.rotLerpRad(viscosity, values.jarHeadYRot, lookYRot + headYRot);
            values.jarHeadXRot = Mth.rotLerpRad(viscosity, values.jarHeadXRot, headXRot + headXRot);
            jarYRot = values.jarHeadYRot - lookYRot - headYRot;
            jarXRot = values.jarHeadXRot - headXRot - headXRot;
        }
        return new RenderData(mode, crouching, values.crouchYRot, jarYRot, jarXRot);
    }

    public static boolean submitInstead(AvatarRenderer<?> vanillaRenderer, AvatarRenderState state, PoseStack poseStack,
                                        SubmitNodeCollector collector, CameraRenderState camera) {
        RenderData data = getRenderData(state);
        if (data == null) return false;
        LivingEntityRenderer<?, AvatarRenderState, ?> renderer = switch (data.mode()) {
            case PICKLE -> PickleRenderer.INSTANCE;
            case JARMAN -> JarredRenderer.INSTANCE;
            case JAR_HEAD -> null;
        };
        if (renderer == null) return false;

        Vec3 offset = renderer.getRenderOffset(state).subtract(vanillaRenderer.getRenderOffset(state));
        poseStack.pushPose();
        poseStack.translate(offset);
        renderer.submit(state, poseStack, collector, camera);
        poseStack.popPose();
        return true;
    }

    public enum Mode {
        PICKLE, JAR_HEAD, JARMAN
    }


    public record RenderData(Mode mode, boolean crouching, float crouchYRot, float jarHeadYRot, float jarHeadXRot) {
    }

}
