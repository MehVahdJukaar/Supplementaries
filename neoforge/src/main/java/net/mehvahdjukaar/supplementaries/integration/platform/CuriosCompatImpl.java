package net.mehvahdjukaar.supplementaries.integration.platform;

import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.items.KeyItem;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

public class CuriosCompatImpl {

    @SuppressWarnings("all")
    public static void init() {
        RegHelper.register(Supplementaries.res("curio"), () -> (StreamCodec) Curio.CODEC, SlotReference.TYPE_REGISTRY_KEY);
    }

    public static KeyLockableTile.KeyStatus getKey(Player player, String password) {
        var inv = CuriosApi.getCuriosInventoryOrNull(player);
        if (inv == null) return KeyLockableTile.KeyStatus.NO_KEY;

        List<SlotResult> found = inv.findCurios(i -> i.is(ModTags.KEYS) || i.getItem() instanceof KeyItem);
        if (found.isEmpty()) return KeyLockableTile.KeyStatus.NO_KEY;
        for (var slot : found) {
            ItemStack stack = slot.stack();
            if (IKeyLockable.getKeyStatus(stack, password).isCorrect()) {
                return KeyLockableTile.KeyStatus.CORRECT_KEY;
            }
        }
        return KeyLockableTile.KeyStatus.INCORRECT_KEY;
    }

    public static SlotReference getQuiver(Player player) {
        var inv = CuriosApi.getCuriosInventoryOrNull(player);
        if (inv == null) {
            return SlotReference.EMPTY;
        }
        var found = inv.findFirstCurio(ModRegistry.QUIVER_ITEM.get());
        if (found.isPresent()) {
            var context = found.get().slotContext();
            return new Curio(context.identifier(), context.index());
        }
        return SlotReference.EMPTY;
    }

    public record Curio(String id, int index) implements SlotReference {

        public static final StreamCodec<RegistryFriendlyByteBuf, Curio> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Curio::id,
                ByteBufCodecs.INT, Curio::index,
                Curio::new
        );

        @Override
        public ItemStack get(LivingEntity player) {
            return CuriosApi.getCuriosInventory(player)
                    .flatMap(inv -> inv.findCurio(id, index))
                    .map(SlotResult::stack).orElse(ItemStack.EMPTY);
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ? extends SlotReference> getCodec() {
            return CODEC;
        }
    }

}
