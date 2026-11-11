package net.mehvahdjukaar.supplementaries.common.block.fire_behaviors;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class SpawnMobBehavior implements IFireItemBehavior {

    private final Function<ItemStack, EntityType<?>> entityTypeSupplier;

    public SpawnMobBehavior(Function<ItemStack, EntityType<?>> entityTypeSupplier) {
        this.entityTypeSupplier = entityTypeSupplier;
    }

    public SpawnMobBehavior(EntityType<?> entityType) {
        this.entityTypeSupplier = (s) -> entityType;
    }

    @Override
    public boolean fire(ItemStack stack, ServerLevel level, Vec3 firePos, Vec3 direction, float power, int inaccuracy, @Nullable Entity owner) {
        EntityType<?> type = entityTypeSupplier.apply(stack);
        try {
            Entity e = spawnMob(type, level, firePos, direction, power, stack, owner);
            if (e != null) {
                level.gameEvent(null, GameEvent.ENTITY_PLACE, BlockPos.containing(firePos));
                //update client velocity
                /// NetworkHelper.sendToAllClientPlayersInDefaultRange(level, BlockPos.containing(firePos),
                //         new ClientBoundSendKnockbackPacket(e.getDeltaMovement(), e.getId()));
                return true;
            }
        } catch (Exception exception) {
            Supplementaries.LOGGER.error("Error while dispensing spawn egg from trapped present at {}", BlockPos.containing(firePos), exception);
        }
        return false;
    }

    @Nullable
    protected <T extends Entity> T spawnMob(EntityType<T> entityType, ServerLevel serverLevel,
                                            Vec3 firePos, Vec3 direction, float power, @Nullable ItemStack stack,
                                            @Nullable Entity createdBy) {

        // we cant call spawn as we want no sound nor any custom equipment due to difficulty
        T entity = entityType.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
        if (entity != null) {

            if (stack != null) {
                // adds item stuff to entity
                Player pl = (createdBy instanceof Player p) ? p : null;
                EntityType.createDefaultStackConfig(serverLevel, stack, pl).accept(entity);
            }

            entity.setPos(firePos.x(), firePos.y(), firePos.z());
            entity.snapTo(firePos.x(), firePos.y(), firePos.z(), Mth.wrapDegrees(serverLevel.getRandom().nextFloat() * 360.0F), 0.0F);

            entity.setDeltaMovement(direction.scale(power));
            entity.needsSync = true;
            entity.hurtMarked = true;

            if (entity instanceof Mob mob) {
                mob.yHeadRot = mob.getYRot();
                mob.yBodyRot = mob.getYRot();
                mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(mob.blockPosition()),
                        EntitySpawnReason.DISPENSER, null);
                mob.playAmbientSound();
            }
            serverLevel.addFreshEntity(entity);
        }
        return entity;
    }


}
