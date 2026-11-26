package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mehvahdjukaar.supplementaries.common.items.ShulkerShellItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Function;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Items.class)
public abstract class ItemsMixin {

    @Shadow
    private static Item registerItem(String name, Function<Item.Properties, Item> itemFactory) {
        throw new AssertionError();
    }

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE",
            ordinal = 0,
            target = "Lnet/minecraft/world/item/Items;registerItem(Ljava/lang/String;)Lnet/minecraft/world/item/Item;"

    ),
            allow = 1,
            require = 1,
            slice = @Slice(
                    from = @At(
                            value = "CONSTANT",
                            args = "stringValue=shulker_shell"
                    )
            ))
    private static Item supp$overrideShulkerShell(String name, Operation<Item> original) {
        return registerItem(name, ShulkerShellItem::new);
    }
}
