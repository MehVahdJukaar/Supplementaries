package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.supplementaries.client.TextUtils;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.IdentityHashMap;
import java.util.Map;


public class SignPostBlockTileRenderer implements BlockEntityRenderer<SignPostBlockTile, SignPostBlockTileRenderer.State> {
    public static final Map<WoodType, BlockStateModel> MODELS = new IdentityHashMap<>();
    private final Font font;

    public SignPostBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        font = context.font();
        MODELS.clear();
        for (var e : ClientRegistry.WAY_SIGN_MODELS.get().entrySet()) {
            MODELS.put(e.getKey(), ClientHelper.getStandaloneModel(e.getValue()));
        }
    }

    public record SignText(SignPostBlockTile.Sign sign, FormattedCharSequence text, int maxWidth,
                           TextUtil.RenderProperties properties) {
    }

    public static class State extends BlockEntityRenderState {
        @Nullable
        public SignText up;
        @Nullable
        public SignText down;
        public float offset;
    }

    public static void emitSigns(QuadEmitter emitter, RandomSource random,
                                 SignPostBlockTile.Sign signUp, SignPostBlockTile.Sign signDown, Float zOffset) {

        boolean up = signUp.active();
        boolean down = signDown.active();
        //render signs
        if (up || down) {
            PoseStack poseStack = new PoseStack();

            if (down) {
                emitSign(poseStack, emitter, random, signDown, zOffset);
            }

            if (up) {
                poseStack.translate(0, 0.5, 0);
                emitSign(poseStack, emitter, random, signUp, zOffset);
            }
        }
    }

    public static void emitSign(PoseStack posestack, QuadEmitter emitter, RandomSource random,
                                SignPostBlockTile.Sign sign, Float zOffset) {
        BlockStateModel model = MODELS.get(sign.woodType());
        if (model == null) return;
        posestack.pushPose();

        boolean left = sign.left();
        posestack.translate(0.5, 0.5, 0.5);
        posestack.mulPose(Axis.YP.rotationDegrees(sign.yaw() - 90));

        //null offset needs to be the same as wall facing one
        float z = -10 / 16f;
        if (zOffset != null) {
            z += zOffset;
        }
        posestack.translate(0, 0, z);


        //sign block
        if (!left) {
            posestack.mulPose(RotHlpr.YN180);
            posestack.translate(0, 0, -0.3125);
        }
        posestack.translate(-0.5, -0.5, -0.25);
        emitter.transform(new Matrix4f(posestack.last().pose()));
        emitter.emitAll(model, null, null, null, random);

        posestack.popPose();
    }

    @VirtualOverride("neoforge")
    public AABB getRenderBoundingBox(SignPostBlockTile tile) {
        return new AABB(tile.getBlockPos()).inflate(0.1);
    }

    @Override
    public int getViewDistance() {
        return 32;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SignPostBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.up = null;
        state.down = null;

        var signUp = tile.getSignUp();
        var signDown = tile.getSignDown();
        if (!signUp.active() && !signDown.active()) return;

        //don't render signs from far away
        LOD lod = LOD.at(tile);
        if (!lod.isNear()) return;

        float offset = (tile.getOffset() - 0.5f + 1 / 16f);
        state.offset = offset;

        if (signUp.active() && !lod.isPlaneCulled(signUp.getNormal(), offset, 0)) {
            var v = new Vector3f(1, 0, 0);
            v.rotateY(signUp.yaw() * Mth.DEG_TO_RAD);
            var textProperties = tile.getTextHolder(0).computeRenderProperties(state.lightCoords, v, lod::isVeryNear);
            state.up = new SignText(signUp, tile.getTextHolder(0).getRenderMessages(0, font),
                    tile.getTextHolder(0).getMaxLineVisualWidth(), textProperties);
        }

        if (signDown.active() && !lod.isPlaneCulled(signDown.getNormal(), offset, 0)) {
            Vector3f normalVector = new Vector3f(1, 0, 0);
            normalVector.rotateY(signDown.yaw() * Mth.DEG_TO_RAD);

            var textProperties = tile.getTextHolder(1).computeRenderProperties(state.lightCoords, normalVector, lod::isVeryNear);
            //  state.down = new SignText(signDown, tile.getTextHolder(0).getRenderMessages(0, font), textProperties);
            state.down = new SignText(signDown, tile.getTextHolder(1).getRenderMessages(0, font),
                    tile.getTextHolder(1).getMaxLineVisualWidth(), textProperties);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if ((state.up == null) && state.down == null) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);

        if (state.up != null) {
            submitSignText(state.up, state.offset, poseStack, collector);
        }
        if (state.down != null) {
            poseStack.translate(0, -0.5, 0);
            submitSignText(state.down, state.offset, poseStack, collector);
        }
        poseStack.popPose();
    }

    private void submitSignText(SignText text, float zOffset, PoseStack matrixStackIn, SubmitNodeCollector collector) {

        matrixStackIn.pushPose();
        int o = text.sign.left() ? 1 : -1;

        matrixStackIn.mulPose(Axis.YP.rotationDegrees(text.sign.yaw() - 90));

        matrixStackIn.translate(-0.03125 * o, 0.28125, zOffset + 0.005);
        matrixStackIn.scale(0.010416667F, -0.010416667F, 0.010416667F);

        TextUtils.submitTextLine(text.text, text.maxWidth, -4, font, matrixStackIn, collector, text.properties);
        matrixStackIn.popPose();

    }
}
