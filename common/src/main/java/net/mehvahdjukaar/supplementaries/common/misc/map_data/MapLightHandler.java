package net.mehvahdjukaar.supplementaries.common.misc.map_data;

import com.mojang.blaze3d.platform.NativeImage;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData;
import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSyncAmbientLightPacket;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;


// Experimental. Can be activated by mods.

public class MapLightHandler {

    public static final CustomMapData.Type<Patch, LightData> LIGHT_DATA =
            MapDataRegistry.registerCustomMapSavedData(Supplementaries.res("light_data"), LightData::new,
                    Patch.STREAM_CODEC);
    private static boolean enabled = false;

    public static void init() {
    }

    public static LightData getLightData(MapItemSavedData data) {
        return LIGHT_DATA.get(data);
    }

    public static boolean isActive() {
        return enabled;
    }

    // call to activate light on maps
    public static void setActive(boolean on) {
        enabled = on;
    }

    @Deprecated(forRemoval = true)
    // Call to set lightmap. Has to be 16x16
    @ClientOnly
    public static void setLightMap(@Nullable NativeImage map) {
        MapLightClient.setLightMap(map);
    }

    @ApiStatus.Internal
    public static void sendDataToClient(ServerPlayer player) {
        if (enabled) {
            NetworkHelper.sendToClientPlayer(player, new ClientBoundSyncAmbientLightPacket(player.level().registryAccess()));
        }
    }

    public static class Counter implements CustomMapData.DirtyCounter {
        private int minDirtyX = 0;
        private int maxDirtyX = 127;
        private int minDirtyZ = 0;
        private int maxDirtyZ = 127;
        private boolean posDirty = true;

        public void markDirty(int x, int z) {
            if (this.posDirty) {
                this.minDirtyX = Math.min(this.minDirtyX, x);
                this.minDirtyZ = Math.min(this.minDirtyZ, z);
                this.maxDirtyX = Math.max(this.maxDirtyX, x);
                this.maxDirtyZ = Math.max(this.maxDirtyZ, z);
            } else {
                //reset
                this.posDirty = true;
                this.minDirtyX = x;
                this.minDirtyZ = z;
                this.maxDirtyX = x;
                this.maxDirtyZ = z;
            }
        }

        @Override
        public boolean isDirty() {
            return posDirty;
        }

        @Override
        public void clearDirty() {
            this.posDirty = false;
            this.minDirtyX = 0;
            this.minDirtyZ = 0;
            this.maxDirtyX = 0;
            this.maxDirtyZ = 0;
        }

    }

    public static class LightData implements CustomMapData<Counter, Patch> {

        private static final String LIGHTMAP_TAG = "lightmap";
        private byte[][] data = null;

        protected int getEntry(int x, int z) {
            if (x < 0 || x >= 128 || z < 0 || z >= 128) {
                return 0; //error
            }
            if (data == null || data[x] == null) return 0;
            return Byte.toUnsignedInt(data[x][z]);
        }

        private byte[] getOrCreateRow(int x) {
            if (data == null) {
                data = new byte[128][];
            }
            if (data[x] == null) {
                data[x] = new byte[128];
            }
            return data[x];
        }

        private void addEntry(MapItemSavedData md, int x, int z, int packedLight) {
            byte[] row = getOrCreateRow(x);
            row[z] = (byte) packedLight;
            this.setDirty(md, counter -> counter.markDirty(x, z));
        }

        private void removeEntry(MapItemSavedData md, int x, int z) {
            if (getEntry(x, z) == 0) {
                return;
            }
            data[x][z] = 0;
            this.setDirty(md, counter -> counter.markDirty(x, z));
            for (byte b : data[x]) {
                if (b != 0) return;
            }

            data[x] = null;
        }

        @Override
        public void load(CompoundTag tag, HolderLookup.Provider lookup) {
            if (tag.contains(LIGHTMAP_TAG)) {
                CompoundTag t = tag.getCompound(LIGHTMAP_TAG);
                for (int x = 0; x < 128; x++) {
                    String key = "pos_" + x;
                    if (t.contains(key)) {
                        byte[] rowData = t.getByteArray(key);
                        byte[] row = getOrCreateRow(x);
                        System.arraycopy(rowData, 0, row, 0, rowData.length);
                    }
                }
            }
        }

        @Override
        public void save(CompoundTag tag, HolderLookup.Provider lookup) {
            // save all
            if (data != null) {
                CompoundTag t = new CompoundTag();
                for (int x = 0; x < 128; x++) {
                    if (data[x] != null) {
                        t.putByteArray("pos_" + x, data[x].clone());
                    }
                }
                tag.put(LIGHTMAP_TAG, t);
            }
        }

        @Override
        public void applyUpdatePatch(Patch patch) {
            for (var e : patch.lights.int2ObjectEntrySet()) {
                byte[] rowData = e.getValue();
                byte[] row = getOrCreateRow(e.getIntKey());
                System.arraycopy(rowData, 0, row, patch.minZ, rowData.length);
            }
        }

        @Override
        public Patch createUpdatePatch(Counter counter) {
            int minZ = counter.minDirtyZ;
            Int2ObjectArrayMap<byte[]> lights = new Int2ObjectArrayMap<>();

            if (data != null) {
                for (int x = counter.minDirtyX; x <= counter.maxDirtyX; x++) {
                    byte[] rowData = new byte[counter.maxDirtyZ - minZ + 1];
                    // we need to send a contiguous array. send empty when no data is thee
                    if (data[x] != null) {
                        System.arraycopy(data[x], minZ, rowData, 0, rowData.length);
                    }
                    lights.put(x, rowData);
                }
            }
            return new Patch(minZ, lights);
        }

        @Override
        public boolean persistOnCopyOrLock() {
            return true;
        }

        @Override
        public Type<Patch, ?> getType() {
            return LIGHT_DATA;
        }

        @Override
        public Counter createDirtyCounter() {
            return new Counter();
        }

        public void setLightLevel(int x, int z, int blockLight, int skyLight, MapItemSavedData md) {
            int packed = (blockLight << 4) | (15 - skyLight);
            if (packed == 0) {
                this.removeEntry(md, x, z);
            } else if (packed != this.getEntry(x, z)) {
                this.addEntry(md, x, z, packed);
            }
        }


        public void clear() {
            data = null;
        }
    }

    public record Patch(int minZ, Int2ObjectArrayMap<byte[]> lights) {
        public static final StreamCodec<ByteBuf, Patch> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Patch::minZ,
                ByteBufCodecs.map(Int2ObjectArrayMap::new, ByteBufCodecs.VAR_INT, ByteBufCodecs.BYTE_ARRAY), Patch::lights,
                Patch::new
        );
    }

}