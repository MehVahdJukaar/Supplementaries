package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.common.entities.RedMerchantEntity;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public class RedMerchantRenderer extends MobRenderer<RedMerchantEntity, RedMerchantRenderer.State, VillagerModel> {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public RedMerchantRenderer(EntityRendererProvider.Context context) {
        super(context, new VillagerModel(context.bakeLayer(ClientRegistry.RED_MERCHANT_MODEL)), 0.5F);

        //raw, VillagerModel wants exactly VillagerRenderState
        this.addLayer(new CustomHeadLayer(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        this.addLayer(new CrossedArmsItemLayer(this));
    }

    public static LayerDefinition createMesh() {
        MeshDefinition meshdefinition = VillagerModel.createBodyModel();
        PartDefinition partdefinition = meshdefinition.getRoot();

        //pose resets every frame
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offset(0, 1 - 0.9375F, 0));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F)),
                PartPose.offset(0, -1, 0));

        hat.addOrReplaceChild("hat_rim", CubeListBuilder.create()
                        .texOffs(30, 47)
                        .addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F),
                PartPose.rotation((-(float) Math.PI / 2F), 0.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RedMerchantEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HoldingEntityRenderState.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
        state.isUnhappy = entity.getUnhappyCounter() > 0;
        state.texture = entity.getDisplayName().getString().toLowerCase(Locale.ROOT).equals("morshu") ?
                ModTextures.ORANGE_MERCHANT :
                MiscUtils.getFestivity().isChristmas() ? ModTextures.RED_MERCHANT_CHRISTMAS : ModTextures.RED_MERCHANT;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    @Override
    protected void scale(State state, PoseStack matrixStack) {
        matrixStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    public static class State extends VillagerRenderState {
        public Identifier texture = ModTextures.RED_MERCHANT;
    }
}
