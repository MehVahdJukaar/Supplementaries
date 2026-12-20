package net.mehvahdjukaar.supplementaries.integration.platform;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CCCompatImpl {

    public static void setup() {
    }

    public static int getPages(ItemStack itemstack) {
        return 0;
    }

    public static String[] getText(ItemStack itemstack) {
        return new String[0];
    }

    public static boolean isPrintedBook(Item item) {
        return false;
    }

    public static void init() {
    }
}

//TODO: 26.1 cc tweaked jar is still 1.21.1
/*
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import dan200.computercraft.shared.media.items.PrintoutData;
import dan200.computercraft.shared.media.items.PrintoutItem;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpeakerBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.Objects;

public class CCCompatImpl {

    public static void setup() {
        PeripheralLookup.get().registerForBlockEntity((tile, direction) -> {
            if (tile.ccPeripheral == null) tile.ccPeripheral = new CannonPeripheral(tile);
            return (IPeripheral) tile.ccPeripheral;
        }, ModRegistry.CANNON_TILE.get());

        PeripheralLookup.get().registerForBlockEntity((tile, direction) -> {
            if (tile.ccHack == null) tile.ccHack = new SpeakerPeripheral(tile);
            return (IPeripheral) tile.ccHack;
        }, ModRegistry.SPEAKER_BLOCK_TILE.get());
    }

    public static int getPages(ItemStack itemstack) {
        return PrintoutData.getOrEmpty(itemstack).pages();
    }

    public static String[] getText(ItemStack itemstack) {
        return PrintoutData.getOrEmpty(itemstack).lines()
                .stream().map(PrintoutData.Line::text).toArray(String[]::new);
    }

    public static boolean isPrintedBook(Item item) {
        return item instanceof PrintoutItem;
    }

    public static void init() {
    }

    @SuppressWarnings({"ClassCanBeRecord"})
    public static final class SpeakerPeripheral implements IPeripheral {
        private final SpeakerBlockTile tile;

        public SpeakerPeripheral(SpeakerBlockTile tile) {
            this.tile = tile;
        }

        @LuaFunction(mainThread = true)
        public void setNarrator(SpeakerBlockTile.Mode mode) {
            tile.setMode(mode);
            tile.setChanged();
        }

        @LuaFunction
        public SpeakerBlockTile.Mode getMode() {
            return tile.getMode();
        }

        @LuaFunction
        public String getMessage() {
            return tile.getMessage(false).getString();
        }

        @LuaFunction(mainThread = true)
        public void setMessage(String message) {
            tile.setMessage(Component.literal(message));
            tile.setChanged();
        }

        @LuaFunction
        public String getName() {
            return tile.getName().getString();
        }

        @LuaFunction(mainThread = true)
        public void setName(String name) {
            tile.setCustomName(Component.literal(name));
            tile.setChanged();
        }

        @LuaFunction
        public double getVolume() {
            return tile.getVolume();
        }

        @LuaFunction(mainThread = true)
        public void setVolume(double volume) {
            tile.setVolume(volume);
            tile.setChanged();
        }

        @LuaFunction(mainThread = true)
        public void activate() {
            tile.sendMessage();
        }

        @NotNull
        @Override
        public String getType() {
            return "speaker_block";
        }

        @Override
        public boolean equals(@Nullable IPeripheral other) {
            return Objects.equals(this, other);
        }

        public SpeakerBlockTile tile() {
            return tile;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (SpeakerPeripheral) obj;
            return this.tile == that.tile;
        }

        @Override
        public int hashCode() {
            return Objects.hash(tile);
        }

        @Override
        public String toString() {
            return "SpeakerPeripheral[" +
                    "tile=" + tile + ']';
        }

    }


    public static final class CannonPeripheral implements IPeripheral {
        private final CannonBlockTile tile;

        public CannonPeripheral(CannonBlockTile tile) {
            this.tile = tile;
        }

        @LuaFunction
        public float getYaw() {
            Quaternionf orientation = tile.getLocalOrientation(1);
            EntityAngles angles = EntityAngles.fromQuaternion(orientation);
            return angles.yaw();
        }

        @LuaFunction(mainThread = true)
        public void setYaw(double value) {
            Quaternionf orientation = tile.getLocalOrientation(1);
            EntityAngles angles = EntityAngles.fromQuaternion(orientation);
            angles = EntityAngles.of(angles.pitch(), (float) value); //both deg

            tile.setLocalOrientation(angles.toQuaternion());
            tile.setChanged();
            tile.syncToClients(false);
        }

        @LuaFunction
        public float getPitch() {
            Quaternionf orientation = tile.getLocalOrientation(1);
            EntityAngles angles = EntityAngles.fromQuaternion(orientation);
            return angles.pitch();
        }

        @LuaFunction(mainThread = true)
        public void setPitch(double value) {
            Quaternionf orientation = tile.getLocalOrientation(1);
            EntityAngles angles = EntityAngles.fromQuaternion(orientation);
            angles = EntityAngles.of((float) value, angles.yaw()); //both deg

            tile.setLocalOrientation(angles.toQuaternion());

            tile.setChanged();
            tile.syncToClients(false);
        }

        @LuaFunction
        public byte getPower() {
            return tile.getPowerLevel();
        }

        @LuaFunction(mainThread = true)
        public void setPower(int inPower) {
            byte power = (byte) Math.clamp(inPower, 1, CannonBlockTile.MAX_POWER_LEVEL);
            tile.setFirePower(power);
            tile.setChanged();
            tile.syncToClients(false);
        }

        @LuaFunction(mainThread = true)
        public void ignite() {
            tile.ignite(null);
        }

        @Override
        public String getType() {
            return "cannon";
        }

        @Override
        public boolean equals(@Nullable IPeripheral obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (CannonPeripheral) obj;
            return this.tile == that.tile;
        }

        @Override
        public int hashCode() {
            return Objects.hash(tile);
        }

        @Override
        public String toString() {
            return "CannonPeripheral[" +
                    "tile=" + tile + ']';
        }

    }
}
*/
