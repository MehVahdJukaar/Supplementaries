package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.GlobeRenderData;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.StatueEntityModel;
import net.mehvahdjukaar.supplementaries.common.block.tiles.StatueBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


public class StatueBlockTileRenderer implements BlockEntityRenderer<StatueBlockTile, StatueBlockTileRenderer.State> {
    private final ItemModelResolver itemModelResolver;
    private final PlayerSkinRenderCache skinCache;
    private final StatueEntityModel model;
    private final StatueEntityModel.Cape capeModel;
    private final RandomSource random = RandomSource.create();

    public StatueBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
        skinCache = context.playerSkinRenderCache();
        model = new StatueEntityModel(context);
        capeModel = new StatueEntityModel.Cape(context);
    }

    public static class State extends BlockEntityRenderState {

        public final StatueEntityModel.State model = new StatueEntityModel.State();
        public final ItemStackRenderState item = new ItemStackRenderState();
        public final ItemStackRenderState headItem = new ItemStackRenderState();
        public boolean pumpkinHead;
        public Identifier skin;
        @Nullable
        public Identifier cape;
        @Nullable
        public Component name;
        @Nullable
        public BlockState candle;
        @Nullable
        public GlobeRenderData globe;
    }

    //same as entity logic
    protected boolean canRenderName(StatueBlockTile tile, Vec3 cameraPos) {
        if (Minecraft.renderNames()) {
            HitResult hit = Minecraft.getInstance().hitResult;
            if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = tile.getBlockPos();
                BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
                if (pos.equals(hitPos)) {
                    double d0 = cameraPos.distanceToSqr(pos.getCenter());
                    return d0 < 16 * 16;
                }
            }
        }
        return false;
    }

    @Override
    public State createRenderState() {
        return new State();
    }


    @Override
    public void extractRenderState(StatueBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        ResolvableProfile gameProfile = tile.getPlayerSkin();

        state.name = null;
        if (gameProfile != null && this.canRenderName(tile, cameraPos)) {
            var name = gameProfile.name();
            if (name.isPresent()) {
                state.name = Component.literal(name.get());
            }
        }
        if (gameProfile == null) {
            state.skin = ModTextures.STATUE;
            state.model.slim = false;
            state.cape = null;
        } else {
            PlayerSkin playerSkin = skinCache.getOrDefault(gameProfile).playerSkin();
            state.skin = playerSkin.body().texturePath();
            state.model.slim = playerSkin.model() == PlayerModelType.SLIM;
            ClientAsset.Texture cape = playerSkin.cape();
            state.cape = cape == null ? null : cape.texturePath();
        }

        StatueBlockTile.StatuePose pose = tile.getPose();
        ItemStack stack = tile.getDisplayedItem();
        int seed = (int) tile.getBlockPos().asLong();

        state.model.showHead = true;
        state.pumpkinHead = false;
        state.headItem.clear();
        if (MiscUtils.getFestivity().isHalloween()) {
            state.model.showHead = false;
            if (pose == StatueBlockTile.StatuePose.STANDING) {
                pose = StatueBlockTile.StatuePose.HOLDING;
                stack = Items.JACK_O_LANTERN.getDefaultInstance();
            } else {
                state.pumpkinHead = true;
                itemModelResolver.updateForTopItem(state.headItem, Items.CARVED_PUMPKIN.getDefaultInstance(),
                        ItemDisplayContext.FIXED, tile.getLevel(), null, seed);
            }
        } else if (MiscUtils.getFestivity().isChristmas() || MiscUtils.getFestivity().isBirthday() ||
                MiscUtils.getFestivity().isAprilsFool()) {
            itemModelResolver.updateForTopItem(state.headItem, ModRegistry.CONFETTI_POPPER.get().getDefaultInstance(),
                    ItemDisplayContext.HEAD, tile.getLevel(), null, seed);
        }

        long gameTime = tile.getLevel().getGameTime();
        BlockPos pos = tile.getBlockPos();
        state.model.ticks = gameTime;
        state.model.partialTicks = partialTicks;
        state.model.dir = tile.getDirection();
        state.model.pose = pose;
        state.model.waving = tile.isWaving();
        state.model.capeTime = ((float) Math.floorMod((pos.getX() * 7L + pos.getY() * 9L + pos.getZ() * 13L) + gameTime, 100L) + partialTicks) / 100.0F;

        state.candle = pose == StatueBlockTile.StatuePose.CANDLE ? tile.hasCandle() : null;
        state.item.clear();
        state.globe = null;
        if (pose.isGlobe()) {
            state.globe = GlobeManager.computeRenderData(false, stack.get(DataComponents.CUSTOM_NAME));
        } else if (pose != StatueBlockTile.StatuePose.STANDING && pose != StatueBlockTile.StatuePose.CANDLE) {
            itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null, seed);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);

        if (state.name != null) {
            PedestalBlockTileRenderer.submitName(state.name, 0.875f, poseStack, collector, light, camera);
        }

        poseStack.mulPose(RotHlpr.rot(state.model.dir));
        poseStack.scale(-1, -1, 1);

        poseStack.translate(0, -0.25, 0);

        StatueBlockTile.StatuePose pose = state.model.pose;

        if (!state.headItem.isEmpty()) {
            poseStack.pushPose();
            if (state.pumpkinHead) {
                poseStack.scale(-0.625f, -0.625f, 0.625f);
                poseStack.translate(0, 0.1875, 0);
            } else {
                float scale = 0.5f;
                poseStack.translate(0, -1 / 16f, 0);
                poseStack.scale(-scale, -scale, scale);
            }
            state.headItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }


        poseStack.pushPose();
        poseStack.scale(0.5f, +0.499f, 0.5f);

        collector.submitModel(model, state.model, poseStack, RenderTypes.entityTranslucent(state.skin),
                light, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);

        if (state.cape != null) {
            collector.submitModel(capeModel, state.model, poseStack, RenderTypes.entityTranslucent(state.cape),
                    light, OverlayTexture.NO_OVERLAY, 0, null);
        }

        poseStack.popPose();


        switch (pose) {
            case STANDING:
                break;
            case CANDLE:
                poseStack.scale(1f, -1f, -1f);
                poseStack.translate(-0.5, -0.6875, -0.3125);
                RenderUtil.submitBlockModel(poseStack, collector, RenderUtil.getBlockModel(state.candle), null, null, state.candle,
                        random, true, light, OverlayTexture.NO_OVERLAY);
                break;
            default:
                //holding
                poseStack.scale(-0.5f, -0.5f, 0.5f);

                if (pose == StatueBlockTile.StatuePose.SWORD) {
                    poseStack.translate(-0.35, -1.0625, 0.0);
                    poseStack.mulPose(RotHlpr.Z135);
                } else if (pose == StatueBlockTile.StatuePose.TOOL) {
                    poseStack.translate(-0.4, -1.25, 0.0);
                    poseStack.mulPose(RotHlpr.Z135);
                }

                poseStack.translate(0, -0.5, -0.5);
                if (pose.isGlobe()) {
                    if (GlobeBlockTileRenderer.INSTANCE != null && state.globe != null) {
                        boolean sepia = pose == StatueBlockTile.StatuePose.SEPIA_GLOBE;
                        GlobeBlockTileRenderer.INSTANCE.submitGlobe(state.globe, poseStack, collector,
                                light, OverlayTexture.NO_OVERLAY, sepia, camera);
                    }
                } else {
                    state.item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
                }

        }


        poseStack.popPose();
    }

}
