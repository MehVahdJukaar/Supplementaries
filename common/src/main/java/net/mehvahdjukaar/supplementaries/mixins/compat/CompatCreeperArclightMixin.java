package net.mehvahdjukaar.supplementaries.mixins.compat;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.mehvahdjukaar.moonlight.api.misc.OptionalMixin;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.entities.IPartyCreeper;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundParticlePacket;
import net.mehvahdjukaar.supplementaries.common.network.SyncPartyCreeperPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

@OptionalMixin(value = "io.izzel.arclight.common.mixin.core.world.entity.monster.CreeperMixin")
@Mixin(Creeper.class)
public abstract class CompatCreeperArclightMixin extends Monster implements IPartyCreeper {

    @Unique
    private boolean supplementaries$festive = false;

    protected CompatCreeperArclightMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean supplementaries$isFestive() {
        return this.supplementaries$festive;
    }

    @Override
    public void supplementaries$setFestive(boolean festive) {
        this.supplementaries$festive = festive;
        if (!level().isClientSide()) {
            //only needed when entity is alraedy spawned
            NetworkHelper.sendToAllClientPlayersTrackingEntity(this,
                    new SyncPartyCreeperPacket(this));
        }
    }

    @WrapWithCondition(method = "explodeCreeper",
            require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)V"))
    public boolean supp$checkPartyCreeper(ServerLevel instance, Entity source, double x, double y, double z, float radius, Level.ExplosionInteraction explosionInteraction) {
        if (supplementaries$festive) {
            ClientBoundParticlePacket packet = new ClientBoundParticlePacket(new Vec3(x, y + this.getBbHeight() / 2, z), ClientBoundParticlePacket.Kind.CONFETTI_EXPLOSION,
                    null, (int) radius);

            NetworkHelper.sendToAllClientPlayersTrackingEntity(this, packet);
            return false;
        }
        return true;
    }

    @Inject(method = "addAdditionalSaveData",
            require = 0,
            at = @At("TAIL"))
    public void supp$addPartyCreeperData(ValueOutput output, CallbackInfo ci) {
        if (this.supplementaries$festive) {
            output.putBoolean("Party", true);
        }
    }

    @Inject(method = "readAdditionalSaveData",
            require = 0,
            at = @At("TAIL"))
    public void supp$readPartyCreeperData(ValueInput input, CallbackInfo ci) {
        if (input.getBooleanOr("Party", false)) {
            this.supplementaries$setFestive(true);
        }
    }
}
