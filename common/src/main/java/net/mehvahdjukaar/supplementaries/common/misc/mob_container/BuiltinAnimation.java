package net.mehvahdjukaar.supplementaries.common.misc.mob_container;

import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Codec;
import net.mehvahdjukaar.moonlight.api.util.codec.CodecUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public abstract class BuiltinAnimation<T extends Entity> {

    protected float jumpY = 0;
    protected float prevJumpY = 0;
    protected float yVel = 0;

    @Nullable
    public static <E extends Entity> BuiltinAnimation<E> get(E entity, Type type) {
        if (type == Type.BUILTIN) {
            if (entity instanceof Slime slime) return new SlimeAnim(slime);
            else if (entity instanceof Chicken chicken) return new ChickenAnim(chicken);
            else if (entity instanceof Rabbit rabbit) return new RabbitAnim(rabbit);
            else if (entity instanceof Parrot parrot) return new ParrotAnim(parrot);
            else if (entity instanceof Endermite endermite) return new EndermiteAnim(endermite);
            else if (entity instanceof Frog frog) return new FrogAnim(frog);
            else if (entity instanceof Bat bat) return new BatAnim(bat);
            else if (entity instanceof Ghast || entity instanceof HappyGhast) return new GhastAnim<>(entity);
            else if (entity instanceof CopperGolem golem) return new CopperGolemAnim(golem);
            else if (entity instanceof Cat cat) return new CatAnim(cat);
        } else if (type == Type.FLOATING) {
            return new FloatingAnim<>(entity);
        }
        return null;
    }

    protected void tick(T mob, Level world, BlockPos pos) {
        if (world.isClientSide()) {
            mob.yOld = mob.getY();
            float dy = jumpY - prevJumpY;
            if (dy != 0) {
                mob.setPos(mob.getX(), mob.getY() + dy, mob.getZ());
            }
            this.prevJumpY = this.jumpY;
        }
    }

    public enum Type implements StringRepresentable {
        NONE,
        LAND,
        AIR,
        FLOATING,
        BUILTIN; //hardcoded ones

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        public static final StreamCodec<FriendlyByteBuf, Type> STREAM_CODEC = CodecUtils.enumStreamCodec(Type.class);

        public boolean isFlying() {
            return this == AIR || this == FLOATING;
        }

        public boolean isLand() {
            return this == LAND;
        }

        public boolean isFloating() {
            return this == FLOATING;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    private static class FloatingAnim<M extends Entity> extends BuiltinAnimation<M> {

        private FloatingAnim(M entity) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {
                this.jumpY = 0.04f * Mth.sin(mob.tickCount / 10f) - 0.03f;
                super.tick(mob, world, pos);
            }
        }
    }

    private static class SlimeAnim<M extends Slime> extends BuiltinAnimation<M> {

        private SlimeAnim(M slime) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {

                mob.squish += (mob.targetSquish - mob.squish) * 0.5F;
                mob.oSquish = mob.squish;
                //move
                if (this.yVel != 0)
                    this.jumpY = Math.max(0, this.jumpY + this.yVel);
                if (jumpY != 0) {
                    //decelerate
                    this.yVel = this.yVel - 0.040f;
                }
                //on ground
                else {
                    if (this.yVel != 0) {
                        //land
                        this.yVel = 0;
                        mob.targetSquish = -0.5f;
                    }
                    if (world.getRandom().nextFloat() > 0.985) {
                        //jump
                        this.yVel = 0.15f;
                        mob.targetSquish = 1.0F;
                    }
                }
                mob.targetSquish *= 0.6F;
                super.tick(mob, world, pos);
            }
        }
    }

    private static class ChickenAnim<M extends Chicken> extends BuiltinAnimation<M> {

        public ChickenAnim(Chicken chicken) {
            super();
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            RandomSource rand = world.getRandom();
            if (world instanceof ServerLevel serverLevel) {
                if (--mob.eggTime <= 0) {
                    mob.dropFromGiftLootTable(serverLevel, BuiltInLootTables.CHICKEN_LAY, mob::spawnAtLocation);
                    mob.eggTime = rand.nextInt(6000) + 6000;
                }
            } else {
                mob.aiStep();
                if (world.getRandom().nextFloat() > (mob.onGround() ? 0.99 : 0.88)) {
                    mob.setOnGround(!mob.onGround());
                }
            }
        }
    }

    private static class RabbitAnim<M extends Rabbit> extends BuiltinAnimation<M> {

        public RabbitAnim(Rabbit rabbit) {
            super();
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {

                //move
                if (this.yVel != 0)
                    this.jumpY = Math.max(0, this.jumpY + this.yVel);
                if (jumpY != 0) {
                    //decelerate
                    this.yVel = this.yVel - 0.017f;
                }
                //on ground
                else {
                    if (this.yVel != 0) {
                        //land
                        this.yVel = 0;
                    }
                    if (world.getRandom().nextFloat() > 0.985) {
                        //jump
                        this.yVel = 0.093f;
                        mob.startJumping();
                    }
                }
                //handles actual animation without using reflections
                mob.aiStep();
                super.tick(mob, world, pos);
                //TODO: living tick causes collisions to happen
            }
        }
    }

    private static class ParrotAnim<M extends Parrot> extends BuiltinAnimation<M> {

        public ParrotAnim(Parrot parrot) {
            super();
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {

                mob.aiStep();
                boolean p = mob.isPartyParrot();
                mob.setOnGround(p);
                this.jumpY = p ? 0 : 0.0625f;
                super.tick(mob, world, pos);
            }
        }
    }

    private static class EndermiteAnim<M extends Endermite> extends BuiltinAnimation<M> {

        public EndermiteAnim(Endermite endermite) {
            super();
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {

                if (world.getRandom().nextFloat() > 0.7f) {
                    world.addParticle(ParticleTypes.PORTAL, pos.getX() + 0.5f, pos.getY() + 0.2f,
                            pos.getZ() + 0.5f, (world.getRandom().nextDouble() - 0.5D) * 2.0D,
                            -world.getRandom().nextDouble(), (world.getRandom().nextDouble() - 0.5D) * 2.0D);
                }
            }
        }
    }

    private static class FrogAnim<M extends Frog> extends BuiltinAnimation<M> {

        private int croakTicks = 0;

        public FrogAnim(Frog frog) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {
                if (croakTicks > 0) {
                    if (--croakTicks == 0) mob.croakAnimationState.stop(); //croak anim is 3 secodns
                } else if (world.getRandom().nextFloat() > 0.995f) {
                    croakTicks = 60;
                    mob.croakAnimationState.start(mob.tickCount);
                }
            }
        }
    }

    private static class BatAnim<M extends Bat> extends BuiltinAnimation<M> {

        private int flyTicks = 0;

        public BatAnim(Bat bat) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {
                RandomSource rand = world.getRandom();
                if (flyTicks > 0) {
                    flyTicks--;
                    this.jumpY = 0.04f * Mth.sin(mob.tickCount / 3f);
                } else {
                    jumpY = 0;
                    if (rand.nextFloat() > 0.996f) flyTicks = 20 + rand.nextInt(40);
                }

                boolean resting = flyTicks == 0;
                mob.setResting(resting);
                if (resting) {
                    mob.flyAnimationState.stop();
                    mob.restAnimationState.startIfStopped(mob.tickCount);
                } else {
                    mob.restAnimationState.stop();

                    mob.flyAnimationState.startIfStopped(mob.tickCount);
                }
                super.tick(mob, world, pos);
            }
        }
    }

    private static class GhastAnim<M extends Entity> extends BuiltinAnimation<M> {
        private GhastAnim(M ghast) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {
                this.jumpY = 0.04f * Mth.sin(mob.tickCount / 14f);
                super.tick(mob, world, pos);
            }
        }
    }

    private static class CopperGolemAnim<M extends CopperGolem> extends BuiltinAnimation<M> {
        private int spinCooldown = 100;

        public CopperGolemAnim(CopperGolem golem) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide() && --spinCooldown <= 0) {
                spinCooldown = 200 + world.getRandom().nextInt(40);
                mob.getIdleAnimationState().start(mob.tickCount);
            }
        }
    }


    private static class CatAnim<M extends Cat> extends BuiltinAnimation<M> {
        public CatAnim(Cat cat) {
        }

        @Override
        public void tick(M mob, Level world, BlockPos pos) {
            if (world.isClientSide()) {
                mob.setInSittingPose(true);
            }
        }
    }
}
