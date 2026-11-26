package net.mehvahdjukaar.supplementaries.integration.platform;

import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.world.entity.player.Player;

public class CuriosCompatImpl {

    public static void init() {
    }

    public static SlotReference getQuiver(Player player) {
        return SlotReference.EMPTY;
    }

    public static KeyLockableTile.KeyStatus getKey(Player player, String password) {
        return IKeyLockable.KeyStatus.NO_KEY;
    }
}
