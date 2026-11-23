package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.PlundererItemInHandRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.PlundererParrotOnShoulderLayer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.PlundererModel;
import net.mehvahdjukaar.supplementaries.common.entities.PlundererEntity;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public class PlundererRenderer extends IllagerRenderer<PlundererEntity, PlundererRenderer.State> {

    public PlundererRenderer(EntityRendererProvider.Context context) {
        super(context, new PlundererModel(context.bakeLayer(ClientRegistry.PLUNDERER_MODEL)), 0.5F);
        this.addLayer(new PlundererItemInHandRenderer(this));
        this.addLayer(new PlundererParrotOnShoulderLayer(this, context.getModelSet()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PlundererEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isUsingSpyglass = entity.isUsingSpyglass();
        state.spyglassInMainHand = entity.getUsedItemHand() == InteractionHand.MAIN_HAND;
        state.parrotLeft = PlundererParrotOnShoulderLayer.ShoulderParrot.of(entity.getShoulderEntityLeft());
        state.parrotRight = PlundererParrotOnShoulderLayer.ShoulderParrot.of(entity.getShoulderEntityRight());
        if (state.isUsingSpyglass) {
            this.itemModelResolver.updateForLiving(state.spyglass, Items.SPYGLASS.getDefaultInstance(),
                    ItemDisplayContext.HEAD, entity);
        } else {
            state.spyglass.clear();
        }
    }

    /**
     * Returns the location of an entity's texture.
     */
    @Override
    public Identifier getTextureLocation(State state) {
        return ModTextures.PLUNDERER;
    }

    public static class State extends IllagerRenderState {
        public boolean isUsingSpyglass;
        public boolean spyglassInMainHand;
        public final ItemStackRenderState spyglass = new ItemStackRenderState();
        @Nullable
        public PlundererParrotOnShoulderLayer.ShoulderParrot parrotLeft;
        @Nullable
        public PlundererParrotOnShoulderLayer.ShoulderParrot parrotRight;
    }

}
