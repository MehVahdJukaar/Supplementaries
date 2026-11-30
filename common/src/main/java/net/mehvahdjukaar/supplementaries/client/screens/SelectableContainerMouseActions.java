package net.mehvahdjukaar.supplementaries.client.screens;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundCycleSelectableContainerItemPacket;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.ItemSlotMouseAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2i;

public class SelectableContainerMouseActions implements ItemSlotMouseAction {
    private final ScrollWheelHandler scrollWheelHandler;

    public SelectableContainerMouseActions() {
        this.scrollWheelHandler = new ScrollWheelHandler();
    }


    @Override
    public boolean matches(Slot slot) {
        return slot.getItem().getItem() instanceof SelectableContainerItem<?, ?>;
    }

    @Override
    public boolean onMouseScrolled(double scrollX, double scrollY, int slotIndex, ItemStack itemStack) {
        if (!(itemStack.getItem() instanceof SelectableContainerItem<?, ?> item)) return false;

        var data = itemStack.get(item.getComponentType());
        if (data == null || data.isEmpty()) {
            return false;
        } else {
            Vector2i wheelXY = this.scrollWheelHandler.onMouseScroll(scrollX, scrollY);
            int wheel = wheelXY.y == 0 ? -wheelXY.x : wheelXY.y;
            if (wheel != 0) {
                this.cycleSelectedItem(item, itemStack, slotIndex, -wheel);
            }

            return true;
        }
    }

    @Override
    public void onStopHovering(Slot hoveredSlot) {
        //bundles reset selection here. quivers hold it!
    }

    @Override
    public void onSlotClicked(Slot slot, ContainerInput containerInput) {
    }

    private void cycleSelectedItem(SelectableContainerItem<?, ?> item, ItemStack itemStack, int slotIndex, int amount) {
        item.modify(itemStack, m -> m.cycle(amount));
        NetworkHelper.sendToServer(new ServerBoundCycleSelectableContainerItemPacket(amount, SlotReference.menu(slotIndex)));
    }
}
