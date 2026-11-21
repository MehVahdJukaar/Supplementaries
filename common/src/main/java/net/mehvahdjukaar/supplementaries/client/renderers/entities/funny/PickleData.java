package net.mehvahdjukaar.supplementaries.client.renderers.entities.funny;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.network.PicklePacket;
import net.mehvahdjukaar.supplementaries.common.utils.Credits;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

//server and client side. might move into data
public class PickleData {

    protected static final Map<UUID, PickleValues> PICKLE_PLAYERS = new HashMap<>();
    private static final UUID ME = UUID.fromString("898b3a39-e486-405c-a873-d6b472dc3ba2");
    private static final PickleValues DEF = new PickleValues();

    static {
        for (UUID id : Credits.INSTANCE.getDevs()) {
            PickleValues value = new PickleValues();
            PICKLE_PLAYERS.put(id, value);
            if (ME.equals(id)) value.toggle(true, true);
        }
    }

    //reset
    public static void onPlayerLogOff() {
        for (PickleValues val : PICKLE_PLAYERS.values()) {
            val.reset();
        }
    }

    public static void onPlayerLogin(Player player) {
        for (var e : PICKLE_PLAYERS.entrySet()) {
            boolean on = e.getValue().isOn();
            var id = e.getKey();
            if (on) {
                //to client
                if (player instanceof ServerPlayer sp) {
                    NetworkHelper.sendToClientPlayer(sp, new PicklePacket(id, on, e.getValue().isJar));
                }
            }
        }
    }

    public static boolean isDev(UUID id, boolean isJar) {
        return PICKLE_PLAYERS.containsKey(id); //isJar ? id.equals(ME) :
    }

    public static void set(UUID id, boolean on, boolean isJar) {
        PICKLE_PLAYERS.getOrDefault(id, DEF).toggle(on, isJar);
    }

    public static PickleValues get(UUID id) {
        return PICKLE_PLAYERS.getOrDefault(id, DEF);
    }

    public static boolean isActive(UUID id) {
        return PICKLE_PLAYERS.getOrDefault(id, DEF).isOn();
    }

    public static class PickleValues {
        private boolean on = false;
        private boolean isJar = false;

        protected boolean wasCrouching = false;
        protected float crouchYRot = 0;
        protected float jarHeadYRot = 0;
        protected float jarHeadXRot = 0;

        public void toggle(boolean on, boolean isJar) {
            this.isJar = isJar;
            this.on = on;
        }

        public void reset() {
            this.on = false;
        }

        public boolean isOn() {
            return this.on;
        }

        public boolean isJar() {
            return isJar;
        }
    }

}
