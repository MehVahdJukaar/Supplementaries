package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.IPartyCreeper;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

public abstract class PartyHatLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {

    protected final ModelPart string;
    protected final ModelPart parentHead;

    public PartyHatLayer(RenderLayerParent<S, M> renderer, EntityModelSet entityModels) {
        super(renderer);
        this.string = entityModels.bakeLayer(ClientRegistry.PARTY_CREEPER_MODEL);
        this.parentHead = getParentHead(renderer);
    }

    public static LayerDefinition createMesh() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F,
                        CubeDeformation.NONE), PartPose.ZERO);
        if (PlatHelper.getPlatform().isFabric()) {
            partDefinition.addOrReplaceChild("hat_1", CubeListBuilder.create()
                            .texOffs(0, 32 - 9)
                            .addBox(-4.0F, -16.0F, 0.0F, 8.0F, 9.0F, 0.0F,
                                    new CubeDeformation(4 * Mth.sqrt(2) - 4, 0, 0)),
                    PartPose.rotation(0, Mth.PI / 4, 0));
            partDefinition.addOrReplaceChild("hat_2", CubeListBuilder.create()
                            .texOffs(0, 32 - 9)
                            .addBox(-4.0F, -16.0F, 0.0F, 8.0F, 9.0F, 0.0F,
                                    new CubeDeformation(4 * Mth.sqrt(2) - 4, 0, 0)),
                    PartPose.rotation(0, -Mth.PI / 4, 0));
        }
        return LayerDefinition.create(meshDefinition, 32, 32);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state, float yRot, float xRot) {
        if (!state.isInvisible && hasHat(state)) {
            poseStack.pushPose();

            this.string.loadPose(this.parentHead.storePose());
            collector.submitModelPart(string, poseStack, RenderTypes.entityCutoutZOffset(ModTextures.PARTY_CREEPER),
                    packedLight, LivingEntityRenderer.getOverlayCoords(state, 0.0F), null);
            this.submitExtra(poseStack, collector, packedLight, state);
            poseStack.popPose();
        }
    }

    protected void submitExtra(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state) {
    }

    protected abstract ModelPart getParentHead(RenderLayerParent<S, M> renderer);

    protected abstract boolean hasHat(S state);

    public static class Generic<P extends HumanoidRenderState> extends PartyHatLayer<P, HumanoidModel<P>> {
        public Generic(RenderLayerParent<P, HumanoidModel<P>> renderer, EntityModelSet entityModels) {
            super(renderer, entityModels);
        }

        @Override
        protected boolean hasHat(P state) {
            return state.headEquipment.getItem() == ModRegistry.CONFETTI_POPPER.get();
        }

        @Override
        protected ModelPart getParentHead(RenderLayerParent<P, HumanoidModel<P>> renderer) {
            return this.getParentModel().head;
        }

    }

    public static class Creeper extends PartyHatLayer<CreeperRenderState, CreeperModel> {
        // only there when creeper is festive
        public static final ExtraEntityRenderDataKey<ItemStackRenderState> HAT = ExtraEntityRenderDataKey.create(Supplementaries.res("party_creeper_hat"));

        private final boolean rendersItem;

        public Creeper(RenderLayerParent<CreeperRenderState, CreeperModel> renderer, EntityModelSet entityModels) {
            super(renderer, entityModels);
            this.rendersItem = PlatHelper.getPlatform().isForge();
        }

        @Nullable
        public static ItemStackRenderState extractHat(net.minecraft.world.entity.monster.Creeper creeper, CreeperRenderState state, float partialTicks) {
            if (!(creeper instanceof IPartyCreeper pc) || !pc.supplementaries$isFestive()) return null;
            ItemStackRenderState item = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(item,
                    ModRegistry.CONFETTI_POPPER.get().getDefaultInstance(), ItemDisplayContext.HEAD, creeper);
            return item;
        }

        @Override
        protected boolean hasHat(CreeperRenderState state) {
            return HAT.get(state) != null;
        }

        @Override
        protected ModelPart getParentHead(RenderLayerParent<CreeperRenderState, CreeperModel> renderer) {
            return getParentModel().root().getChild("head");
        }

        @Override
        protected void submitExtra(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CreeperRenderState state) {
            if (this.rendersItem) {
                parentHead.translateAndRotate(poseStack);
                CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
                HAT.get(state).submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        }
    }
}
