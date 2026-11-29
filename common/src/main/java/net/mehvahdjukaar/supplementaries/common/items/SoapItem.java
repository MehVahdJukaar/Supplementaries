package net.mehvahdjukaar.supplementaries.common.items;

import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ConversionParams;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundParticlePacket;
import net.mehvahdjukaar.supplementaries.common.utils.SoapWashableHelper;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.integration.CavernsAndChasmsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.EnvironmentalCompat;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class SoapItem extends Item {

    public static final FoodProperties SOAP_FOOD = (new FoodProperties.Builder())
            .nutrition(0).saturationModifier(0.1F).alwaysEdible().build();

    public SoapItem(Properties pProperties) {
        super(pProperties.food(SOAP_FOOD, Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 120, 2)))
                .build()));
    }

    public static boolean hasBeenEatenBefore(Player player, Level level) {
        Identifier res = Supplementaries.res("husbandry/soap");
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            AdvancementHolder a = serverLevel.getServer().getAdvancements().get(res);
            if (a != null) {
                return serverPlayer.getAdvancements().getOrStartProgress(a).isDone();
            }
        } else if (player instanceof LocalPlayer localPlayer) {
            var advancements = localPlayer.connection.getAdvancements();
            AdvancementHolder a = advancements.get(res);
            return a != null;
        }
        return false;
    }

    //needed because some entities don't fire the normal method so we use event instead
    @EventCalled
    public static boolean interactWithEntity(ItemStack stack, Player player, Entity target, InteractionHand hand) {
        Level level = player.level();
        boolean success = false;

        if (target instanceof LivingEntity le && ModData.SLIMED_DATA.getOrCreate(le).isSlimed()) {
            ModData.SLIMED_DATA.getOrCreate(le).clear(le);
            success = true;
        } else if (target instanceof Sheep s && s.getColor() != DyeColor.WHITE) {
            s.setColor(DyeColor.WHITE);
            success = true;
        } else if (target instanceof WitherSkeleton s) {

            var wither = s.convertTo(EntityType.SKELETON, ConversionParams.single(s, true, true),
                    EntitySpawnReason.CONVERSION, converted -> {
                    });
            if (wither != null) {
                wither.snapTo(wither.position(), target.getYRot(), target.getXRot());
                target = wither;
                success = true;
            }
        } else if (target instanceof Slime s) {
            s.hurt(level.damageSources().playerAttack(player), 2);
            success = true;
        } else if (target instanceof Pig pig && CompatHandler.ENVIRONMENTAL &&
                EnvironmentalCompat.maybeCleanMuddyPig(pig)) {
            success = true;
        } else if (CompatHandler.CAVERNS_AND_CHASMS &&
                CavernsAndChasmsCompat.maybeCleanDirtyRat(target)) {
            success = true;
        } else if (target instanceof Mob m && washBodyArmor(m, player)) {
            success = true;
        } else if (target instanceof TamableAnimal ta && ta.isOwnedBy(player)) {
            if (target instanceof Wolf wolf) {
                wolf.setCollarColor(DyeColor.RED);
                wolf.isWet = true;
                //TODO: test on servers
                //wolf.level.broadcastEntityEvent(wolf, (byte)8);
            }
            ta.setOrderedToSit(true);
            if (level instanceof ServerLevel serverLevel) {
                // extra particles for these mobs
                var p = target instanceof Cat ? ParticleTypes.ANGRY_VILLAGER : ParticleTypes.HEART;
                serverLevel.sendParticles(p, target.getX(), target.getEyeY(), target.getZ(), 1,
                        0, 0, 0, 0);
            }
            success = true;
        }

        if (success) {
            playEffectsAndConsume(stack, player, target);
            return true;
        }
        return false;
    }

    private static boolean washBodyArmor(Mob mob, Player player) {
        if (mob instanceof TamableAnimal ta && !ta.isOwnedBy(player)) return false;
        ItemStack armor = mob.getItemBySlot(EquipmentSlot.BODY);
        if (!SoapWashableHelper.canCleanColor(armor.getItem())) return false;

        if (armor.has(DataComponents.DYED_COLOR)) {
            armor = armor.copy();
            armor.remove(DataComponents.DYED_COLOR);
        } else if (armor.is(ItemTags.HARNESSES) && !armor.is(Items.WHITE_HARNESS)) {
            armor = armor.transmuteCopy(Items.WHITE_HARNESS);
        } else return false;
        mob.setItemSlot(EquipmentSlot.BODY, armor);
        return true;
    }

    private static void playEffectsAndConsume(ItemStack stack, Player player, Entity entity) {
        Level level = player.level();
        // called on both sides so we pass the player
        level.playSound(player, entity, ModSounds.SOAP_WASH.get(), SoundSource.PLAYERS, 1.0F,
                0.9f + level.getRandom().nextFloat() * 0.3f);
        if (!level.isClientSide()) {
            // spawn particles
            NetworkHelper.sendToAllClientPlayersTrackingEntityAndSelf(entity,
                    new ClientBoundParticlePacket(entity,
                            ClientBoundParticlePacket.Kind.BUBBLE_CLEAN_ENTITY));
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        VibeChecker.assertSameLevel(level, player);
        ItemStack stack = player.getItemInHand(hand);
        // clean self
        SlimedData slimedData = ModData.SLIMED_DATA.getOrCreate(player);
        if (slimedData.isSlimed()) {
            slimedData.clear(player);
            playEffectsAndConsume(stack, player, player);
            return InteractionResult.SUCCESS;
        }
        if (!hasBeenEatenBefore(player, level)) {
            if (player.canEat(true)) {
                player.startUsingItem(hand);
                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.FAIL;
            }
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity entity) {

        if (!pLevel.isClientSide()) {
            NetworkHelper.sendToAllClientPlayersTrackingEntityAndSelf(entity,
                    new ClientBoundParticlePacket(entity,
                            ClientBoundParticlePacket.Kind.BUBBLE_EAT, entity.getViewVector(1)));
        }
        return super.finishUsingItem(pStack, pLevel, entity);
    }

}
