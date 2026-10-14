package net.mehvahdjukaar.supplementaries.mixins;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerPlayer.class)
public interface ServerPlayerAccessor {

    @Invoker("setShoulderEntityRight")
    void invokeSetShoulderEntityRight(CompoundTag entityCompound);

    @Invoker("setShoulderEntityLeft")
    void invokeSetShoulderEntityLeft(CompoundTag entityCompound);
}
