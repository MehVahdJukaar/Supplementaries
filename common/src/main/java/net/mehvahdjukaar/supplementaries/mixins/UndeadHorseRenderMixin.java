package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.common.block.IConvertableHorse;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(UndeadHorseRenderer.class)
public abstract class UndeadHorseRenderMixin extends AbstractHorseRenderer<AbstractHorse, EquineRenderState, AbstractEquineModel<EquineRenderState>> {

    protected UndeadHorseRenderMixin(EntityRendererProvider.Context context, AbstractEquineModel<EquineRenderState> model, AbstractEquineModel<EquineRenderState> babyModel) {
        super(context, model, babyModel);
    }

    @Override
    public void extractRenderState(AbstractHorse horse, EquineRenderState state, float partialTicks) {
        super.extractRenderState(horse, state, partialTicks);
        //eeeh
        if ((horse instanceof IConvertableHorse dataHolder) && dataHolder.supp$isConverting()) {
            state.isFullyFrozen = true;
        }
    }
}
