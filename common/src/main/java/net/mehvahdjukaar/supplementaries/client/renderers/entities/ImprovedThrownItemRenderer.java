package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;

public class ImprovedThrownItemRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T, ImprovedThrownItemRenderer.State> {
    public static final float MIN_CAMERA_DISTANCE_SQUARED = 7;
    private final ItemModelResolver itemModelResolver;
    protected final float scale;

    public ImprovedThrownItemRenderer(EntityRendererProvider.Context context, float scale) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.scale = scale;
    }

    public ImprovedThrownItemRenderer(EntityRendererProvider.Context context) {
        this(context, 1.0F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.NONE, entity);
        state.scale = this.getScale(entity);
    }

    // better centered and can render on first 2 ticks
    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.ageInTicks < 2 && state.distanceToCameraSq < MIN_CAMERA_DISTANCE_SQUARED) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight / 2, 0);
        float s = state.scale * 0.5f;
        poseStack.scale(s, s, s);
        poseStack.mulPose(camera.orientation);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    protected float getScale(T entity) {
        return this.scale;
    }

    public static class State extends ThrownItemRenderState {
        public float scale;
    }
}
