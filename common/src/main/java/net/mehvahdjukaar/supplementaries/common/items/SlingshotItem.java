package net.mehvahdjukaar.supplementaries.common.items;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.geom.ModelPart;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacementsAPI;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.SlingshotProjectileEntity;
import net.mehvahdjukaar.supplementaries.common.events.overrides.InteractEventsHandler;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.mixins.ServerPlayerAccessor;
import net.mehvahdjukaar.supplementaries.reg.ModEnchantments;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.function.Predicate;

public class SlingshotItem extends ProjectileWeaponItem implements IFirstPersonAnimationProvider, IThirdPersonAnimationProvider {

    public SlingshotItem(Properties properties) {
        super(properties);
    }

    private static float applyPowerModifiers(ItemStack stack, float power) {
        boolean noGravity = EnchantmentHelper.has(stack, ModEnchantments.PROJECTILE_NO_GRAVITY.get());
        power *= (float) ((CommonConfigs.Tools.SLINGSHOT_RANGE.get() + (noGravity ? 0.5 : 0)) * 1.1);
        return power;
    }

    private static Vector3f getShootVector(LivingEntity shooter, float angle) {
        Vector3f vector3f;
        Vec3 vec3 = shooter.getUpVector(1.0F);
        Quaternionf quaternionf = new Quaternionf().setAngleAxis((angle * (float) (Math.PI / 180.0)), vec3.x, vec3.y, vec3.z);
        Vec3 vec32 = shooter.getViewVector(1.0F);
        vector3f = vec32.toVector3f().rotate(quaternionf);
        return vector3f;
    }

    private static Vector3f getProjectileShotVector(LivingEntity shooter, Vec3 distance, float angle) {
        Vector3f vector3f = distance.toVector3f().normalize();
        Vector3f vector3f2 = new Vector3f(vector3f).cross(new Vector3f(0.0F, 1.0F, 0.0F));
        if ((double) vector3f2.lengthSquared() <= 1.0E-7) {
            Vec3 vec3 = shooter.getUpVector(1.0F);
            vector3f2 = new Vector3f(vector3f).cross(vec3.toVector3f());
        }

        Vector3f vector3f3 = new Vector3f(vector3f).rotateAxis((float) (Math.PI / 2), vector3f2.x, vector3f2.y, vector3f2.z);
        return new Vector3f(vector3f).rotateAxis(angle * (float) (Math.PI / 180.0), vector3f3.x, vector3f3.y, vector3f3.z);
    }

    //shoot pitches for multi shot
    private static float getShotPitch(RandomSource random, int index) {
        return index == 0 ? 1.0F : getRandomShotPitch((index & 1) == 1, random);
    }

    private static float getRandomShotPitch(boolean isHighPitched, RandomSource random) {
        float f = isHighPitched ? 0.63F : 0.43F;
        return 1.0F / (random.nextFloat() * 0.5F + 1.8F) + f;
    }

    // same as bow but with float argument AND variable charge duration
    public static float getPowerForTime(float charge, ItemStack stack, LivingEntity entity) {
        float f = charge / getChargeDuration(stack, entity);
        f = (f * f + f * 2.0F) / 3.0F;
        if (f > 1.0F) {
            f = 1.0F;
        }

        return f;
    }

    //actual use duration, in seconds i guess
    public static int getChargeDuration(ItemStack stack, LivingEntity shooter) {
        float f = EnchantmentHelper.modifyCrossbowChargingTime(stack, shooter, CommonConfigs.Tools.SLINGSHOT_CHARGE.get()) / 20f;
        return Mth.floor(f * 20.0F);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeCharged) {
        //same as bow
        if (entity instanceof ServerPlayer player) {

            int useDuration = this.getUseDuration(stack, entity) - timeCharged;
            float power = getPowerForTime(useDuration, stack, entity);
            if ((power >= 0.085D)) {
                if (tryShootingParrot(player, stack, power)) return true;
                ItemStack ammo = player.getProjectile(stack);
                if (!ammo.isEmpty()) {
                    List<ItemStack> projectiles = draw(stack, ammo, player);

                    power = applyPowerModifiers(stack, power);
                    if (!projectiles.isEmpty()) {
                        this.shoot(player.level(), player, player.getUsedItemHand(), stack,
                                projectiles, power, 1.0F, false, null);
                        player.awardStat(Stats.ITEM_USED.get(this));
                    }
                }
            }
        }
        return super.releaseUsing(stack, level, entity, timeCharged);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        return new SlingshotProjectileEntity(level, ammo, weapon, shooter);
    }

    // crossbow code
    @Override
    protected void shootProjectile(
            LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, @Nullable LivingEntity target
    ) {
        Vector3f vector3f;
        if (target != null) {
            double d = target.getX() - shooter.getX();
            double e = target.getZ() - shooter.getZ();
            double f = Math.sqrt(d * d + e * e);
            double g = target.getY(0.3333333333333333) - projectile.getY() + f * 0.2F;
            vector3f = getProjectileShotVector(shooter, new Vec3(d, g, e), angle);
        } else {
            vector3f = getShootVector(shooter, angle);
        }

        projectile.shoot(vector3f.x(), vector3f.y(), vector3f.z(), velocity, inaccuracy);
        float pitch = getShotPitch(shooter.getRandom(), index);
        shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                ModSounds.SLINGSHOT_SHOOT.get(), shooter.getSoundSource(), 1.0F, pitch);
    }

    //this is max use time
    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        VibeChecker.assertSameLevel(level, player);
        ItemStack itemstack = player.getItemInHand(hand);
        boolean flag = this.getAllSupportedProjectiles().test(player.getProjectile(itemstack));

        if (!flag) {
            return InteractionResult.FAIL;
        } else {
            player.startUsingItem(hand);
            player.level().playSound(player, player,
                    getChargeSound(itemstack), SoundSource.PLAYERS, 1.0F,
                    1 * (1.0F / (level.getRandom().nextFloat() * 0.3F + 0.9F)));
            return InteractionResult.CONSUME;
        }
    }

    public SoundEvent getChargeSound(ItemStack stack) {
        var pair = EnchantmentHelper.getHighestLevel(stack, EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME);
        int i = pair == null ? 0 : pair.getSecond();
        return switch (i) {
            case 0 -> ModSounds.SLINGSHOT_CHARGE_0.get();
            case 1 -> ModSounds.SLINGSHOT_CHARGE_1.get();
            case 2 -> ModSounds.SLINGSHOT_CHARGE_2.get();
            default -> ModSounds.SLINGSHOT_CHARGE_3.get();
        };
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return s -> {
            Item i = s.getItem();
            //no buckets
            switch (i) {
                case ThrowablePotionItem throwablePotionItem -> {
                    return CommonConfigs.Tools.SLINGSHOT_POTIONS.get();
                }
                case BombItem bombItem -> {
                    return CommonConfigs.Tools.SLINGSHOT_BOMBS.get();
                }
                case SnowballItem snowballItem -> {
                    return CommonConfigs.Tools.SLINGSHOT_SNOWBALL.get();
                }
                case EnderpearlItem enderpearlItem -> {
                    return CommonConfigs.Tools.SLINGSHOT_ENDERPEARLS.get();
                }
                case FireChargeItem fireChargeItem -> {
                    return CommonConfigs.Tools.SLINGSHOT_FIRECHARGE.get();
                }
                case DispensibleContainerItem dispensibleContainerItem when i.getCraftingRemainder() != null -> {
                    return CommonConfigs.Tools.SLINGSHOT_BUCKETS.get();
                }
                default -> {
                }
            }
            if (s.is(ModTags.SLINGSHOT_DAMAGEABLE)) {
                return true;
            }
            return !(i instanceof DispensibleContainerItem || s.is(ModTags.SLINGSHOT_BLACKLIST)) &&
                    i instanceof BlockItem ||
                    AdditionalItemPlacementsAPI.hasBehavior(i) ||
                    InteractEventsHandler.hasBlockPlacementAssociated(i);
        };
    }

    @Override
    public int getDefaultProjectileRange() {
        return 10;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        //need to use NONE for custom one
        return ItemUseAnimation.NONE;
    }

    //TODO: finish this
    @Override
    public Result poseArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm){
        if (state.isUsingItem && stack.getItem() == this) {
            if (arm == HumanoidArm.LEFT){
                model.leftArm.yRot = MthUtils.wrapRad(0.1F + model.head.yRot);
                model.leftArm.xRot = MthUtils.wrapRad((-(float) Math.PI / 2F) + model.head.xRot);
            } else {
                model.rightArm.yRot = MthUtils.wrapRad(-0.1F + model.head.yRot);
                //model.leftArm.yRot = 0.1F + model.head.yRot + 0.4F;
                model.rightArm.xRot = MthUtils.wrapRad((-(float) Math.PI / 2F) + model.head.xRot);
                //model.leftArm.xRot = (-(float) Math.PI / 2F) + model.head.xRot;

                //animateCrossbowCharge(model.leftArm, model.leftArm, entity, mainHand == HandSide.RIGHT);
            }
            return Result.HANDLED;
        }
        return Result.PASS;
    }

    @Override
    public void animateItemFirstPerson(Player entity, ItemStack stack, InteractionHand hand, HumanoidArm humanoidArm,
                                       PoseStack matrixStack, float partialTicks, float pitch, float attackAnim, float handHeight) {
        //is using item
        if (entity.isUsingItem() && entity.getUseItemRemainingTicks() > 0 && entity.getUsedItemHand() == hand) {
            //bow anim

            float useDuration = stack.getUseDuration(entity) - (entity.getUseItemRemainingTicks() - partialTicks + 1.0F);

            float power = getPowerForTime(useDuration, stack, entity);

            if (power > 0.1F) {
                float f15 = Mth.sin((useDuration - 0.1F) * 1.3F);
                float f18 = power - 0.1F;
                float f20 = f15 * f18;
                matrixStack.translate(0, f20 * 0.004F, 0);
            }

            matrixStack.translate(0, 0, power * 0.04F);
            matrixStack.scale(1.0F, 1.0F, 1.0F + power * 0.2F);
            //matrixStack.mulPose(Axis.YN.rotationDegrees((float)k * 45.0F));
        }
    }


    //parrot dumb
    private boolean tryShootingParrot(ServerPlayer player, ItemStack stack, float power) {
        CompoundTag[] parrots = new CompoundTag[]{
                player.getShoulderEntityLeft(),
                player.getShoulderEntityRight()
        };
        if (parrots[0].isEmpty() && parrots[1].isEmpty()) return false;

        power = applyPowerModifiers(stack, power);
        shootParrots(player.level(), player, player.getUsedItemHand(), stack,
                parrots, power, 1.0F);
        player.awardStat(Stats.ITEM_USED.get(this));

        return true;
    }

    //same as shoot
    private void shootParrots(ServerLevel level, ServerPlayer shooter, InteractionHand hand, ItemStack weapon,
                              CompoundTag[] parrots, float velocity, float inaccuracy) {
        float f = EnchantmentHelper.processProjectileSpread(level, weapon, shooter, 0.0F);
        float g = parrots.length == 1 ? 0.0F : 2.0F * f / (float) (parrots.length - 1);
        float h = (float) ((parrots.length - 1) % 2) * g / 2.0F;
        float i = 1.0F;
        boolean wasParrot = false;
        for (int j = 0; j < parrots.length; ++j) {
            CompoundTag itemStack = parrots[j];
            if (!itemStack.isEmpty()) {
                float k = h + i * (float) ((j + 1) / 2) * g;
                i = -i;
                Entity projectile = createEntityOnShoulder(shooter, j == 0);
                shootParrot(shooter, projectile, j, velocity, inaccuracy, k);
                level.addFreshEntity(projectile);
                weapon.hurtAndBreak(1, shooter, hand);
                if (projectile instanceof Parrot) wasParrot = true;
                if (weapon.isEmpty()) {
                    break;
                }
            }
        }
        if (wasParrot) {
            Utils.awardAdvancement(shooter, Supplementaries.res("husbandry/angry_birds"));
        }
    }

    //same as shootProjectile
    protected void shootParrot(
            LivingEntity shooter, Entity parrot, int index, float velocity, float inaccuracy, float angle) {
        Vector3f vector3f = getShootVector(shooter, angle);
        RandomSource random = parrot.getRandom();
        velocity *= 4;

        //same as projectile shoot
        {
            float x = vector3f.x();
            float y = vector3f.y();
            float z = vector3f.z();
            //same as getMovementToShoot
            Vec3 vec3 = (new Vec3(x, y, z)).normalize().add(random.triangle(0.0, 0.0172275 * (double) inaccuracy), random.triangle(0.0, 0.0172275 * (double) inaccuracy), random.triangle(0.0, 0.0172275 * (double) inaccuracy)).scale(velocity);
            parrot.setDeltaMovement(vec3);
            parrot.needsSync = true;
            double d = vec3.horizontalDistance();
            parrot.setYRot((float) (Mth.atan2(vec3.x, vec3.z) * 57.2957763671875));
            parrot.setXRot((float) (Mth.atan2(vec3.y, d) * 57.2957763671875));
            parrot.yRotO = parrot.getYRot();
            parrot.xRotO = parrot.getXRot();
        }

        float pitch = getShotPitch(shooter.getRandom(), index);
        shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                ModSounds.SLINGSHOT_SHOOT.get(), shooter.getSoundSource(), 1.0F, pitch);
    }


    @Nullable
    private Entity createEntityOnShoulder(ServerPlayer player, boolean left) {
        CompoundTag entityCompound = left ? player.getShoulderEntityLeft() : player.getShoulderEntityRight();
        var e = EntityType.create(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), entityCompound),
                player.level(), EntitySpawnReason.LOAD);
        if (e.isPresent()) {
            if (left) {
                ((ServerPlayerAccessor) player).invokeSetShoulderEntityLeft(new CompoundTag());
            } else {
                ((ServerPlayerAccessor) player).invokeSetShoulderEntityRight(new CompoundTag());
            }
            Entity entity = e.get();
            if (entity instanceof TamableAnimal ta) {
                //ta.setOwnerReference(EntityReference.of(player));
                ta.setOwner(player);
                ta.setOrderedToSit(true);
            }
            entity.setPos(player.getX(), player.getEyeY() - 0.1F, player.getZ());
            player.level().addWithUUID(entity);
            return entity;
        }
        return null;
    }

}
