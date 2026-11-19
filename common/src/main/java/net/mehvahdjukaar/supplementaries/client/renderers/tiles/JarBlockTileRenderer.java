package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import net.mehvahdjukaar.moonlight.api.fluids.client.SoftFluidColors;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBlockTile;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.MobContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;


public class JarBlockTileRenderer implements BlockEntityRenderer<JarBlockTile, JarBlockTileRenderer.State> {
    private static final Vector3f LIQUID_DIMENSIONS = new Vector3f(8 / 16F, 12 / 16f, 1 / 16f);
    private final ItemModelResolver itemModelResolver;


    public JarBlockTileRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    public record Cookie(ItemStackRenderState item, float rot) {
    }

    public record Fluid(float fill, int color, int luminosity, Identifier texture) {
    }

    public static class State extends BlockEntityRenderState {

        public final List<Cookie> cookies = new ArrayList<>();
        @Nullable
        public CageBlockTileRenderer.MobState mob;
        public int fishType = -1;
        public float fishWo;
        public float fishHo;
        public float fishAngle;
        public boolean sand;
        @Nullable
        public Fluid mobFluid;
        @Nullable
        public Fluid fluid;
    }

    public static void submitFluid(Fluid fluid, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        poseStack.pushPose();
        if (fluid.luminosity != 0) light = light & 15728640 | fluid.luminosity << 4;
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(ModMaterials.get(fluid.texture));
        Vector3f dimensions = LIQUID_DIMENSIONS;
        poseStack.translate(0.5, dimensions.z(), 0.5);
        int l = light;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(sprite.atlasLocation()), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            // ps.mulPose(pose.pose());
            ps.last().set(pose);
            VertexUtil.addCube(sprite.wrap(buffer), ps,
                    dimensions.x(),
                    fluid.fill * dimensions.y(),
                    l, fluid.color);
        });
        poseStack.popPose();
    }

    public static void extractCookies(ItemModelResolver resolver, RandomSource rand, Supplier<ItemStack> itemIterator,
                                      List<Cookie> out) {
        out.clear();
        ItemStack cookieStack = itemIterator.get();
        int seed = 0;
        while (!cookieStack.isEmpty()) {
            ItemStackRenderState itemState = new ItemStackRenderState();
            resolver.updateForTopItem(itemState, cookieStack, ItemDisplayContext.FIXED, null, null, seed++);
            out.add(new Cookie(itemState, rand.nextInt(360)));
            cookieStack = itemIterator.get();
        }
    }

    public static void submitCookies(List<Cookie> cookies, PoseStack poseStack, SubmitNodeCollector collector,
                                     int light, int overlay) {
        if (cookies.isEmpty()) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(RotHlpr.XN90);
        poseStack.translate(0, 0, -0.5);
        float scale = 8f / 14f;
        poseStack.scale(scale, scale, scale);
        for (Cookie c : cookies) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(c.rot));
            poseStack.translate(0, 0, 1 / (16f * scale));
            c.item.submit(poseStack, collector, light, overlay, 0);
        }
        poseStack.popPose();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(JarBlockTile tile, State state, float partialTicks, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        long r = tile.getBlockPos().asLong();
        RandomSource rand = RandomSource.create(r);
        int[] i = {0};
        extractCookies(itemModelResolver, rand, () -> {
            int j = i[0]++;
            return (j < tile.getContainerSize()) ? tile.getItem(j) : ItemStack.EMPTY;
        }, state.cookies);

        state.mob = null;
        state.fishType = -1;
        state.sand = false;
        state.mobFluid = null;
        state.fluid = null;

        MobContainer.MobData data = tile.getMobContainer().getData();
        if (data != null) {
            if (data.is2DFish()) {
                long time = System.currentTimeMillis() + r;
                float angle2 = (time % (360 * 3)) / 3f;
                float angle3 = (time % (360 * 350)) / 350f;
                state.fishAngle = (time % (360 * 80)) / 80f;
                state.fishWo = 0.015f * Mth.sin((float) (2 * Math.PI * angle2 / 360));

                state.fishHo = 0.1f * Mth.sin((float) (2 * Math.PI * angle3 / 360));
                state.fishType = data.getFishTexture();
            } else {
                state.mob = CageBlockTileRenderer.extractMob(tile.getLevel(), tile.getBlockPos(), tile.getMobContainer(),
                        partialTicks, state.lightCoords, tile.getDirection());
            }
            var fluid = tile.getMobContainer().shouldRenderWithFluid();
            if (fluid != null && fluid.isPresent()) {
                state.sand = fluid.get().is(MLBuiltinSoftFluids.WATER.getID());
                SoftFluid s = fluid.get().value();
                state.mobFluid = new Fluid(9 / 12f, s.getTintColor(), 0, s.getStillTexture());
            }
        }

        SoftFluidTank tank = tile.getSoftFluidTank();
        if (!tank.isEmpty()) {
            SoftFluid fluid = tank.getFluidValue();
            state.fluid = new Fluid(tank.getHeight(1), SoftFluidColors.getCachedStillColor(tank, (BlockAndTintGetter) tile.getLevel(), tile.getBlockPos()),
                    fluid.getEmissivity(), fluid.getStillTexture());
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        //render cookies
        submitCookies(state.cookies, poseStack, collector, light, OverlayTexture.NO_OVERLAY);
        //render fish
        if (state.fishType >= 0) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            Quaternionf rotation = Axis.YP.rotationDegrees(-state.fishAngle);
            poseStack.mulPose(rotation);
            poseStack.scale(0.625f, 0.625f, 0.625f);
            Vector3f dimensions = LIQUID_DIMENSIONS;

            poseStack.translate(0, -0.2, -0.335 * (dimensions.x() / 0.5f));


            //overlay
            VertexModels.submitFish(poseStack, collector, state.fishWo, state.fishHo, state.fishType, light);
            poseStack.popPose();
        } else if (state.mob != null) {
            poseStack.pushPose();
            CageBlockTileRenderer.submitMob(state.mob, poseStack, collector, camera);
            poseStack.popPose();
        }
        if (state.sand) {
            //sand
            poseStack.pushPose();
            Vector3f dimensions = LIQUID_DIMENSIONS;

            poseStack.translate(0.5, 0.0015 + dimensions.z(), 0.5);

            SpriteId sand = ModMaterials.SAND_MATERIAL;
            TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(sand);
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(sprite.atlasLocation()), (pose, buffer) -> {
                PoseStack ps = new PoseStack();
                ps.last().set(pose);
                VertexUtil.addCube(sprite.wrap(buffer), ps, 0.99f * dimensions.x(), dimensions.y() / 12,
                        light, -1);
            });
            poseStack.popPose();
        }
        if (state.mobFluid != null) {
            submitFluid(state.mobFluid, poseStack, collector, light);
        }
        //render fluid
        if (state.fluid != null) {
            submitFluid(state.fluid, poseStack, collector, light);
        }
    }
}
