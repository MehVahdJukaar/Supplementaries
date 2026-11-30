package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FlanCompat;
import net.mehvahdjukaar.supplementaries.reg.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class BubbleBlowerItem extends Item {

    public BubbleBlowerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        VibeChecker.assertSameLevel(level, player);

        ItemStack itemstack = player.getItemInHand(hand);

        int charges = this.getCharges(itemstack);

        if (charges > 0) {

            if (EnchantmentHelper.has(itemstack, ModEnchantments.SPAWN_BUBBLE_BLOCK.get())) {
                return this.deployBubbleBlock(itemstack, level, player, hand);
            }

            player.startUsingItem(hand);

            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    //bubble block
    private InteractionResult deployBubbleBlock(ItemStack stack, Level level, Player player, InteractionHand hand) {
        double reachDistance = player.getAttributeBaseValue(Attributes.BLOCK_INTERACTION_RANGE);
        if (!player.isCreative()) reachDistance = Math.min(2, reachDistance);
        HitResult result = player.pick(reachDistance, 1, true);

        if (result instanceof BlockHitResult hitResult) {
            BlockPos pos = hitResult.getBlockPos();


            BlockState first = level.getBlockState(pos);
            if (!first.canBeReplaced()) {
                pos = pos.relative(hitResult.getDirection());
            }
            first = level.getBlockState(pos);
            if (first.canBeReplaced()) {

                // manual check as we are raytracing to find pos
                if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hitResult.getDirection(), stack)) {
                    return InteractionResult.FAIL;
                }

                if (CompatHandler.FLAN && !FlanCompat.canPlace(player, pos)) {
                    return InteractionResult.FAIL;
                }

                BlockState bubble = ModRegistry.BUBBLE_BLOCK.get().defaultBlockState();


                level.setBlockAndUpdate(pos, bubble);
                SoundType soundtype = bubble.getSoundType();
                level.playSound(player, pos, soundtype.getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);

                if (!(player.getAbilities().instabuild)) {
                    int charges = this.getCharges(stack);
                    stack.set(ModComponents.CHARGES.get(),
                            Math.clamp(charges - CommonConfigs.Tools.BUBBLE_BLOWER_COST.get(), 0, this.getMaxCharges(stack)));
                }

                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        int charges = this.getCharges(stack);
        if (charges != 0) {
            tooltipComponents.accept(Component.translatable("message.supplementaries.bubble_blower_tooltip",
                    charges, this.getMaxCharges(stack)));
        }
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return this.getCharges(stack) > 0;
    }

    private int getCharges(ItemStack stack) {
        return stack.getOrDefault(ModComponents.CHARGES.get(), 0);
    }

    private int getMaxCharges(ItemStack stack) {
        return stack.getOrDefault(ModComponents.MAX_CHARGES.get(), 0);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xe8a4e4;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int charges = getCharges(stack);
        return Mth.clamp(Math.round(charges * 13.0F / (float) getMaxCharges(stack)), 0, 13);
    }

    @VirtualOverride("neoforge")
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }

    @VirtualOverride("fabric")
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        int oldCharges = getCharges(oldStack);
        int newCharges = getCharges(newStack);
        return oldCharges == newCharges;
    }

    @VirtualOverride("neoforge")
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (slotChanged) return true;
        int oldCharges = getCharges(oldStack);
        int newCharges = getCharges(newStack);
        if (oldCharges != newCharges) return false;
        return !oldStack.equals(newStack);
    }


    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        int charges = this.getCharges(stack);
        int newCharges = charges - 1;
        if (newCharges < 0) {
            entity.stopUsingItem();
            return;
        }
        if (!(entity instanceof Player player) || !(player.getAbilities().instabuild)) {
            stack.set(ModComponents.CHARGES.get(), newCharges);
        }

        int soundLength = 4;
        if (remainingUseDuration % soundLength == 0) {
            Player p = entity instanceof Player pl ? pl : null;
            level.playSound(p, entity, ModSounds.BUBBLE_BLOW.get(), entity.getSoundSource(),
                    1.0F, MthUtils.nextWeighted(level.getRandom(), 0.20f) + 0.95f);
        }
        if (level.isClientSide()) {
            // runs for other players as well. I think
            Vec3 v = entity.getViewVector(0).normalize();
            double x = entity.getX() + v.x;
            double y = entity.getEyeY() + v.y - 0.12;
            double z = entity.getZ() + v.z;
            RandomSource r = entity.getRandom();
            v = v.scale(0.1 + r.nextFloat() * 0.1f);
            double dx = v.x + ((0.5 - r.nextFloat()) * 0.08);
            double dy = v.y + ((0.5 - r.nextFloat()) * 0.04);
            double dz = v.z + ((0.5 - r.nextFloat()) * 0.08);

            level.addParticle(ModParticles.SUDS_PARTICLE.get(), x, y, z, dx, dy, dz);
        } else {
            if (remainingUseDuration % 10 == 0) {
                level.gameEvent(entity, GameEvent.INSTRUMENT_PLAY, entity.position());
            }
        }
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }
}
