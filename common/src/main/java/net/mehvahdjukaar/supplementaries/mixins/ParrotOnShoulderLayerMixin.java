package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParrotOnShoulderLayer.class)
public abstract class ParrotOnShoulderLayerMixin {
    @ModifyExpressionValue(method = "submitOnShoulder",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/animal/parrot/ParrotModel$Pose;ON_SHOULDER:Lnet/minecraft/client/model/animal/parrot/ParrotModel$Pose;"))
    private ParrotModel.Pose supp$renderParty(ParrotModel.Pose original, @Local(argsOnly = true) AvatarRenderState state) {
        if (ClientRegistry.PARTYING_SHOULDER_PARROTS.get(state) != null) return ParrotModel.Pose.PARTY;
        return original;
    }
}
