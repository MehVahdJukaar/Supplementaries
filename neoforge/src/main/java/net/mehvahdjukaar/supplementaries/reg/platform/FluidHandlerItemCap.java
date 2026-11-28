package net.mehvahdjukaar.supplementaries.reg.platform;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

//same as FluidBucketWrapper but with configurable count
public class FluidHandlerItemCap extends ItemAccessResourceHandler<FluidResource> {
    protected final int tankVolume;
    protected final Item empty;
    protected final Item full;
    protected final Fluid fillContent;

    public FluidHandlerItemCap(ItemAccess access, int volume, Item empty, Item full, Fluid fillContent) {
        super(access, 1);
        this.tankVolume = volume;
        this.empty = empty;
        this.full = full;
        this.fillContent = fillContent;
    }

    @Override
    protected FluidResource getResourceFrom(ItemResource accessResource, int index) {
        return accessResource.is(full) ? FluidResource.of(fillContent) : FluidResource.EMPTY;
    }

    @Override
    protected int getAmountFrom(ItemResource accessResource, int index) {
        return accessResource.is(full) ? tankVolume : 0;
    }

    @Override
    protected ItemResource update(ItemResource accessResource, int index, FluidResource newResource, int newAmount) {
        if (newAmount == 0) {
            return ItemResource.of(empty);
        }
        if (newAmount == tankVolume) {
            return ItemResource.of(full);
        }
        return ItemResource.EMPTY;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.getFluid() == fillContent;
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        return tankVolume;
    }
}
