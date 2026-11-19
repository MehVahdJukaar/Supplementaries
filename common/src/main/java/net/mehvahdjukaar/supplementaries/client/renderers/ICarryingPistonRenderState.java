package net.mehvahdjukaar.supplementaries.client.renderers;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jetbrains.annotations.Nullable;

public interface ICarryingPistonRenderState {

    @Nullable
    BlockEntityRenderState supp$getCarriedState();

    void supp$setCarriedState(@Nullable BlockEntityRenderState state);

}