package net.mehvahdjukaar.supplementaries.common.utils;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import com.google.common.base.Suppliers;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.codec.CodecUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.TetraCompat;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ScheduledTick;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.Calendar;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class MiscUtils {

    public static void displayClientMessage(Player player, Component message, boolean actionBar) {
        if (player instanceof ServerPlayer sp) {
            sp.sendSystemMessage(message, actionBar);
        } else if (actionBar) {
            setOverlayMessage(message);
        } else {
            player.sendSystemMessage(message);
        }
    }


    @ClientOnly
    private static void setOverlayMessage(Component message) {
        Minecraft.getInstance().gui.setOverlayMessage(message, false);
    }


    public static final Codec<List<Item>> LENIENT_ITEM_OR_ITEM_LIST = CodecUtils.lenientListOrSingleCodec(
            BuiltInRegistries.ITEM.byNameCodec());
    public static final Codec<List<EntityType<?>>> LENIENT_ENTITY_OR_ITEM_LIST = CodecUtils.lenientListOrSingleCodec(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec());
    //this is how you do it :D
    private static final Supplier<ShulkerBoxBlockEntity> SHULKER_TILE =
            Suppliers.memoize(() -> new ShulkerBoxBlockEntity(BlockPos.ZERO, Blocks.SHULKER_BOX.defaultBlockState()));
    @Deprecated(forRemoval = true)
    public static Festivity FESTIVITY = Festivity.NONE;
    private static Festivity festivity = null;

    public static boolean showsHints(TooltipFlag flagIn) {
        if (PlatHelper.getPhysicalSide().isServer()) return false;
        return ClientConfigs.General.TOOLTIP_HINTS.get();
    }

    @Nullable
    public static Entity cloneEntity(Entity entity, ServerLevel level) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());

        entity.save(out);
        // create new to reset level properly
        return EntityType.create(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()),
                level, EntitySpawnReason.LOAD).orElse(null);
    }

    public static Component truncateComponent(Component message, int maxLength) {
        if (message == null) return null;
        String s = message.getString();
        if (s.length() <= maxLength) return message;
        return Component.literal(s.substring(0, maxLength)).withStyle(message.getStyle());
    }

    public static Festivity getFestivity() {
        if (festivity == null) {
            festivity = Festivity.compute();
            FESTIVITY = festivity;
        }
        return festivity;
    }

    public static boolean isSword(Item i) {
        if (i.builtInRegistryHolder().is(ModTags.STATUE_SWORDS)) return true;
        if (CompatHandler.TETRA && TetraCompat.isTetraSword(i)) return true;
        return i.builtInRegistryHolder().is(ItemTags.SWORDS);
    }

    public static boolean isTool(Item i) {
        if (i.builtInRegistryHolder().is(ModTags.STATUE_TOOLS)) return true;
        if (CompatHandler.TETRA && TetraCompat.isTetraTool(i)) return true;
        return i.builtInRegistryHolder().is(ItemTags.MINING_ENCHANTABLE) ||
                i.builtInRegistryHolder().is(ItemTags.TRIDENT_ENCHANTABLE);
    }

    public static boolean isAllowedInShulker(ItemStack stack, Level level) {
        var te = SHULKER_TILE.get();
        te.setLevel(level);
        boolean first = te.canPlaceItemThroughFace(0, stack, null);
        te.setLevel(null);
        //also check if its container item. Shulker is super inconsistent here. block checks instanceof, gui checks canfitinsidecontainer
        return first && stack.getItem().canFitInsideContainerItems();
    }

    //cylinder distance
    public static boolean withinDistanceDown(BlockPos pos, Vec3 vector, double distW, double distDown) {
        double dx = vector.x() - (pos.getX() + 0.5);
        double dy = vector.y() - (pos.getY() + 0.5);
        double dz = vector.z() - (pos.getZ() + 0.5);
        double myDistW = (dx * dx + dz * dz);
        return (myDistW < (distW * distW) && (dy < distW && dy > -distDown));
    }

    // vanilla is wont allow to tick a block that already has a scheduled tick, even if at an earlier time
    public static void scheduleTickOverridingExisting(ServerLevel level, BlockPos pos, Block block, int delay) {
        var tick = new ScheduledTick<>(block, pos, level.getGameTime() + (long) delay, level.nextSubTickCount());

        var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            level.scheduleTick(pos, block, delay);
            return;
        }

        var container = (LevelChunkTicks<Block>) chunk.getBlockTicks();
        container.removeIf(t -> t.pos().equals(tick.pos()) && t.type() == tick.type());
        container.schedule(tick);
    }

    public enum Festivity {
        NONE,
        HALLOWEEN,
        APRILS_FOOL,
        CHRISTMAS,
        EARTH_DAY,
        ST_VALENTINE,
        MY_BIRTHDAY,
        MOD_BIRTHDAY;

        private static boolean isThisModInDev() {
            Path dir = Path.of("").toAbsolutePath();
            try {
                for (int i = 0; i < 4 && dir != null; i++) {
                    if (dir.resolve("supplementaries.dev").toFile().exists()) return true;
                    dir = dir.getParent();
                }
            }catch (Exception ignored){}
            return false;
        }

        public static Festivity compute() {
            if (PlatHelper.isDev() && isThisModInDev()) {
                Random rand = new Random();
                if (rand.nextFloat() < 0.3f) {
                    return values()[rand.nextInt(values().length - 1) + 1];
                }
            }
            if (PlatHelper.getPhysicalSide().isClient() && ClientConfigs.General.UNFUNNY.get()) {
                return NONE;
            }
            Calendar calendar = Calendar.getInstance();
            int month = calendar.get(Calendar.MONTH);
            int date = calendar.get(Calendar.DATE);
            if ((month == Calendar.OCTOBER && date >= 29) || (month == Calendar.NOVEMBER && date == 1))
                return HALLOWEEN;
            if (month == Calendar.APRIL && date == 1) return APRILS_FOOL;
            if (month == Calendar.FEBRUARY && date == 14) return ST_VALENTINE;
            if (month == Calendar.APRIL && date == 22) return EARTH_DAY;
            if (month == Calendar.DECEMBER && date >= 20) return CHRISTMAS;
            if (month == Calendar.FEBRUARY && date == 7) return MY_BIRTHDAY;
            if (month == Calendar.OCTOBER && date == 9) return MOD_BIRTHDAY;
            return NONE;
        }

        public boolean isHalloween() {
            return this == HALLOWEEN;
        }

        public boolean isAprilsFool() {
            return this == APRILS_FOOL;
        }

        public boolean isStValentine() {
            return this == ST_VALENTINE;
        }

        public boolean isChristmas() {
            return this == CHRISTMAS;
        }

        public boolean isEarthDay() {
            return this == EARTH_DAY;
        }

        public boolean isBirthday() {
            return this == MOD_BIRTHDAY || this == MY_BIRTHDAY;
        }

        public float getCandyWrappingIndex() {
            return switch (this) {
                case HALLOWEEN -> 0.5f;
                case CHRISTMAS -> 1;
                default -> 0;
            };
        }
    }


}
