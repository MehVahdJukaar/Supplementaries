package net.mehvahdjukaar.supplementaries.common.utils.platform;

import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.items.SackItem;
import net.mehvahdjukaar.supplementaries.common.items.components.SafeOwner;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class ItemsUtilImpl {

    public static boolean extractFromContainerItemIntoSlot(Player player, ItemStack containerStack, Slot slot) {
        if (slot.mayPickup(player) && containerStack.getCount() == 1) {

            var handler = getItemHandler(containerStack, player);
            if (handler != null) {
                for (int s = 0; s < handler.size(); s++) {
                    ItemResource selected = handler.getResource(s);
                    if (!selected.isEmpty()) {
                        ItemStack dropped = selected.toStack();
                        if (!slot.mayPlace(dropped)) return false;

                        try (var tx = Transaction.openRoot()) {
                            if (handler.extract(s, selected, 1, tx) != 1) {
                                return false;
                            }
                            tx.commit();
                        }
                        slot.set(dropped);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean addToContainerItem(Player player, ItemStack containerStack, ItemStack stack, Slot slot, boolean simulate, boolean inSlot) {
        if (slot.mayPickup(player) && containerStack.getCount() == 1) {

            var handler = getItemHandler(containerStack, player);
            if (handler != null) {
                if (!inSlot && !simulate) {
                    //result slots refuse aprtial takes
                    int fits = stack.getCount() - ItemUtil.insertItemReturnRemaining(handler, stack.copy(), true, null).getCount();
                    if (fits <= 0) return false;
                    ItemStack taken = slot.safeTake(stack.getCount(), fits, player);
                    if (taken.isEmpty()) return false;

                    ItemStack left = ItemUtil.insertItemReturnRemaining(handler, taken, false, null);
                    if (!left.isEmpty()) {
                        slot.safeInsert(left);
                    }
                    return true;
                }
                ItemStack result = ItemUtil.insertItemReturnRemaining(handler, stack.copy(), simulate, null);
                boolean success = result.isEmpty() || result.getCount() != stack.getCount();
                if (success) {
                    if (simulate) {
                        return true;
                    } else {
                        //this is a mess and probably not even correct
                        if (inSlot) {
                            stack.setCount(result.getCount());
                            ItemStack newStack = containerStack.copy();
                            if (slot.mayPlace(newStack)) {
                                slot.set(newStack);
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    @Nullable
    public static ResourceHandler<ItemResource> getItemHandler(ItemStack containerStack, Player player) {
        if (containerStack.isEmpty()) {
            return null;
        }
        var itemHandler = ItemAccess.forStack(containerStack).getCapability(Capabilities.Item.ITEM);
        if (itemHandler != null) {
            SafeOwner safeOwer = containerStack.get(ModComponents.SAFE_OWNER.get());
            //TODO: safe lock cap. also on fabric
            if (safeOwer != null && !safeOwer.canPlayerOpen(player)) return null;
            return itemHandler;
        }
        return null;
    }

    public static float getEncumbermentFromInventory(ServerPlayer player) {
        float amount = 0;
        // IItemHandler itemHandler = player.getCapability(Capabilities.ItemHandler.ENTITY);

        var itemHandler = player.getCapability(Capabilities.Item.ENTITY);
        if (itemHandler != null) {
            for (int idx = 0; idx < itemHandler.size(); idx++) {
                amount += SackItem.getEncumber(ItemUtil.getStack(itemHandler, idx));
            }

            if (CompatHandler.QUARK) {
                ItemStack backpack = player.getItemBySlot(EquipmentSlot.CHEST);
                amount += QuarkCompat.getEncumbermentFromBackpack(backpack);
            }
        }
        return amount;
    }

    public static KeyLockableTile.KeyStatus getPlayerKeyStatus(Player player, String key) {
        if (key == null) return KeyLockableTile.KeyStatus.CORRECT_KEY;
        KeyLockableTile.KeyStatus found = CompatHandler.getKeyFromModsSlots(player, key);
        if (found == KeyLockableTile.KeyStatus.CORRECT_KEY) return found;

        var itemHandler = player.getCapability(Capabilities.Item.ENTITY);
        if (itemHandler != null) {
            for (int idx = 0; idx < itemHandler.size(); idx++) {
                ItemStack stack = ItemUtil.getStack(itemHandler, idx);
                KeyLockableTile.KeyStatus status = IKeyLockable.getKeyStatus(stack, key);
                if (status == KeyLockableTile.KeyStatus.CORRECT_KEY) {
                    return status;
                } else if (status == KeyLockableTile.KeyStatus.INCORRECT_KEY) {
                    found = status;
                }
            }
        }
        return found;
    }

    public static ItemStack tryExtractingItem(Level level, Direction dir, BlockPos pos, BlockEntity tile) {
        var itemHandler = level.getCapability(Capabilities.Item.BLOCK,
                pos, level.getBlockState(pos), tile, dir);
        if (itemHandler != null) {
            for (int slot = 0; slot < itemHandler.size(); slot++) {
                ItemResource res = itemHandler.getResource(slot);
                if (!res.isEmpty()) {
                    try (var tx = Transaction.openRoot()) {
                        //0 means it can't extract from inventory
                        if (itemHandler.extract(slot, res, 1, tx) == 1) {
                            //    tile.setChanged();
                            tx.commit();
                            if (tile instanceof Container c) c.setChanged();
                            return res.toStack();
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack tryAddingItem(ItemStack stack, Level level, Entity entity) {
        var itemHandler = entity.getCapability(Capabilities.Item.ENTITY);
        if (itemHandler != null) {
            return ItemUtil.insertItemReturnRemaining(itemHandler, stack, false, null);
        }
        return stack;
    }

    public static ItemStack tryAddingItem(ItemStack stack, Level level, Direction dir,
                                          BlockPos pos, BlockState state, @Nullable BlockEntity be) {
        var itemHandler = level.getCapability(Capabilities.Item.BLOCK, pos, state, be, dir);
        if (itemHandler != null) {
            return ItemUtil.insertItemReturnRemaining(itemHandler, stack, false, null);
        }
        return stack;
    }


}
