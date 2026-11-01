package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.candlelight.api.VirtualOverride;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.reg.ModEnchantments;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public abstract class SelectableContainerItem<C extends SelectableContainerContent<M>,
        M extends SelectableContainerContent.Mut<C>> extends Item {

    private static final int BAR_COLOR = ARGB.colorFromFloat(1, 0.4F, 0.4F, 1.0F);


    public SelectableContainerItem(Properties properties) {
        super(properties);
    }

    public abstract DataComponentType<C> getComponentType();

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @VirtualOverride("neoforge")
    public boolean canFitInsideContainerItems(ItemStack stack) {
        return !stack.has(this.getComponentType());
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack myStack, Slot pSlot, ClickAction pAction, Player pPlayer) {
        C initialContents = myStack.get(this.getComponentType());
        if (initialContents == null) {
            return false;
        } else {
            ItemStack other = pSlot.getItem();
            M contents = initialContents.toMutable();
            //add
            if (pAction == ClickAction.PRIMARY && !other.isEmpty()) {
                //invalid items fall through to a normal swap
                if (!canBeInserted(contents, other)) return false;
                if (contents.tryTransfer(pSlot, pPlayer) > 0) {
                    this.playInsertSound(pPlayer);
                } else {
                    this.playInsertFailSound(pPlayer);
                }

                myStack.set(this.getComponentType(), contents.toImmutable());
                this.broadcastChangesOnContainerMenu(pPlayer);
                return true;
            } else if (pAction == ClickAction.SECONDARY && other.isEmpty()) {
                //place into invSlot
                ItemStack itemStack = contents.tryRemovingOne();
                if (itemStack != null) {
                    ItemStack remainder = pSlot.safeInsert(itemStack);
                    if (remainder.getCount() > 0) {
                        contents.tryAdding(remainder);
                    } else {
                        this.playRemoveOneSound(pPlayer);
                    }
                }

                myStack.set(this.getComponentType(), contents.toImmutable());
                this.broadcastChangesOnContainerMenu(pPlayer);
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack myStack, ItemStack pOther, Slot pSlot, ClickAction pAction, Player pPlayer, SlotAccess pAccess) {
        C initialContents = myStack.get(this.getComponentType());
        if (initialContents == null) {
            return false;
        } else {
            M contents = initialContents.toMutable();
            if (pAction == ClickAction.PRIMARY && !pOther.isEmpty()) {
                if (!canBeInserted(contents, pOther)) {
                    return false;
                }

                int inserted = 0;
                if (pSlot.allowModification(pPlayer)) {
                    ItemStack remaining = contents.tryAdding(pOther);
                    inserted = pOther.getCount() - remaining.getCount();
                    pAccess.set(remaining);
                }
                if (inserted > 0) {
                    this.playInsertSound(pPlayer);
                } else {
                    this.playInsertFailSound(pPlayer);
                }

                myStack.set(this.getComponentType(), contents.toImmutable());
                this.broadcastChangesOnContainerMenu(pPlayer);
                return true;
            } else if (pAction == ClickAction.SECONDARY && pOther.isEmpty()) {
                if (pSlot.allowModification(pPlayer)) {
                    ItemStack removed = contents.tryRemovingOne();
                    if (removed != null) {
                        this.playRemoveOneSound(pPlayer);
                        pAccess.set(removed);
                    }
                }

                myStack.set(this.getComponentType(), contents.toImmutable());
                this.broadcastChangesOnContainerMenu(pPlayer);
                return true;
            } else {
                return false;
            }
        }
    }

    private boolean canBeInserted(M contents, ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems() && contents.isItemValid(stack);
    }

    private void broadcastChangesOnContainerMenu(Player player) {
        AbstractContainerMenu containerMenu = player.containerMenu;
        if (containerMenu != null) {
            containerMenu.slotsChanged(player.getInventory());
        }
    }

    @Override
    public InteractionResult use(Level pLevel, Player player, InteractionHand hand) {
        ItemStack myStack = player.getItemInHand(hand);
        if (!myStack.is(this)) return super.use(pLevel, player, hand);

        var data = myStack.get(this.getComponentType());
        if (data == null) return InteractionResult.FAIL;
        var mutable = data.toMutable();

        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack possibleArrowStack = player.getItemInHand(otherHand);

        //try inserting offhand
        if (mutable.isItemValid(possibleArrowStack)) {
            ItemStack remaining = mutable.tryAdding(possibleArrowStack);
            if (!remaining.equals(possibleArrowStack)) {
                this.playInsertSound(player);
                player.setItemInHand(otherHand, remaining);

                myStack.set(this.getComponentType(), mutable.toImmutable());
                return InteractionResult.SUCCESS;
            }
        }

        if (player.isSecondaryUseActive()) {
            if (mutable.cycle()) {
                this.playInsertSound(player);
            }
            myStack.set(this.getComponentType(), mutable.toImmutable());
            return InteractionResult.SUCCESS;
        } else {
            //same as startUsingItem but client only so it does not slow
            if (pLevel.isClientSide()) {
                SelectableContainerItemHud.getInstance().setUsingItem(SlotReference.hand(hand), player);
            }
            this.playRemoveOneSound(player);
            myStack.set(this.getComponentType(), mutable.toImmutable());

            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (level.isClientSide()) {
            SelectableContainerItemHud.getInstance().setUsingItem(SlotReference.EMPTY, livingEntity);
        }
        this.playInsertSound(livingEntity);
        livingEntity.swing(livingEntity.getUsedItemHand());
        return super.releaseUsing(stack, level, livingEntity, timeCharged);
    }

    @Override
    public boolean isBarVisible(ItemStack pStack) {
        var data = pStack.get(this.getComponentType());
        if (data != null) {
            return data.getSelectedCount() > 0;
        }
        return false;
    }

    @Override
    public int getBarWidth(ItemStack pStack) {
        var data = pStack.get(this.getComponentType());
        if (data != null) {
            return data.getBarSize();
        }
        return 0;
    }

    @Override
    public int getBarColor(ItemStack pStack) {
        return BAR_COLOR;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
        var data = pStack.get(this.getComponentType());
        if (data != null) {
            return Optional.of(data);
        }
        return Optional.empty();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        var data = stack.get(this.getComponentType());
        if (data != null) {
            data.addToTooltip(context, tooltipComponents, tooltipFlag, stack);
        }
    }


    @Override
    public void onDestroyed(ItemEntity pItemEntity) {
        var data = pItemEntity.getItem().get(this.getComponentType());
        if (data != null) {
            ItemUtils.onContainerDestroyed(pItemEntity, data.getContentCopy().stream());
        }
    }

    protected void playRemoveOneSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
    }

    protected void playInsertSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
    }

    protected void playInsertFailSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1, 1);
    }

    protected void playDropContentsSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
    }

    public abstract int getMaxSlots();

    //whimsy and carusel
    public static boolean applySelectionEnchantments(ItemStack stack, SelectableContainerContent.Mut<?> data, RandomSource random) {
        if (EnchantmentHelper.has(stack, ModEnchantments.RANDOMIZE_SELECTED_SLOT.get()))
            return data.selectRandom(random);
        if (EnchantmentHelper.has(stack, ModEnchantments.CYCLE_SELECTED_SLOT.get())) return data.cycle();
        return false;
    }

    public boolean modify(ItemStack stack, Function<M, Boolean> consumer) {
        C data = stack.get(this.getComponentType());
        if (data != null) {
            M mutable = data.toMutable();
            if (consumer.apply(mutable)) {
                stack.set(this.getComponentType(), mutable.toImmutable());
                return true;
            }
        }
        return false;
    }
}
