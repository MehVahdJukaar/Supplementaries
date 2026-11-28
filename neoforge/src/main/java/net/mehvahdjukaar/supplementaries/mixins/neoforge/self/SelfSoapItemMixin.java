package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import net.mehvahdjukaar.supplementaries.common.items.SoapItem;
import net.mehvahdjukaar.supplementaries.platform.SupplementariesForge;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SoapItem.class)
public abstract class SelfSoapItemMixin extends Item {

    protected SelfSoapItemMixin(Properties arg) {
        super(arg);
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
        return itemAbility == SupplementariesForge.SOAP_CLEAN;
    }
}
