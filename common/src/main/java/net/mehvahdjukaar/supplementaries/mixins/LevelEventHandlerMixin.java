package net.mehvahdjukaar.supplementaries.mixins;

import com.mojang.datafixers.util.Either;
import net.mehvahdjukaar.supplementaries.common.network.ClientReceivers;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelEventHandler.class)
public abstract class LevelEventHandlerMixin {

    @Inject(method = "notifyNearbyEntities", at = @At("HEAD"))
    private void supp$setPartying(Level level, BlockPos pos, boolean isPartying, CallbackInfo info) {
        ClientReceivers.setDisplayParrotsPartying(level, Either.right(pos), isPartying);
    }
}
