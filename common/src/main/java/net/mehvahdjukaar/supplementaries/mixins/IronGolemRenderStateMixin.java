package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.client.renderers.IThickGolemRenderState;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(IronGolemRenderState.class)
public class IronGolemRenderStateMixin implements IThickGolemRenderState {
    @Unique
    private boolean supp$thick;

    @Override
    public boolean supp$isThick() {
        return supp$thick;
    }

    @Override
    public void supp$setThick(boolean thick) {
        supp$thick = thick;
    }
}
