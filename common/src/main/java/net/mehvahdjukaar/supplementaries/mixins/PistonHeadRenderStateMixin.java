package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.client.renderers.ICarryingPistonRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.PistonHeadRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PistonHeadRenderState.class)
public class PistonHeadRenderStateMixin implements ICarryingPistonRenderState {
    @Unique
    @Nullable
    private BlockEntityRenderState supp$carriedState;


    @Override
    public @Nullable BlockEntityRenderState supp$getCarriedState() {
        return supp$carriedState;
    }

    @Override
    public void supp$setCarriedState(@Nullable BlockEntityRenderState state) {
        supp$carriedState = state;
    }
}
