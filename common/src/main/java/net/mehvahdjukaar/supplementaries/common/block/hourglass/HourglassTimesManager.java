package net.mehvahdjukaar.supplementaries.common.block.hourglass;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.mehvahdjukaar.moonlight.api.misc.SidedInstance;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSendHourglassDataPacket;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.*;

//make a data map?
public class HourglassTimesManager extends SimpleJsonResourceReloadListener<HourglassTimeData> {

    private static final FileToIdConverter LISTER = FileToIdConverter.json("hourglass_dusts");

    private final Map<Item, HourglassTimeData> dustsMap = new Object2ObjectOpenHashMap<>();
    private static final SidedInstance<HourglassTimesManager> INSTANCES = SidedInstance.of(HourglassTimesManager::new);
    private final Set<HourglassTimeData> dusts = new HashSet<>();
    private final HolderLookup.Provider registryAccess;

    public HourglassTimesManager(HolderLookup.Provider registryAccess) {
        super(HourglassTimeData.CODEC, LISTER);
        this.registryAccess = registryAccess;

        INSTANCES.set(registryAccess, this);
    }

    public static HourglassTimesManager getInstance(HolderLookup.Provider ra) {
        return INSTANCES.get(ra);
    }

    public static HourglassTimesManager getInstance(@NotNull Level level) {
        Preconditions.checkNotNull(level);
        return getInstance(level.registryAccess());
    }

    public static void sendDataToClient(ServerPlayer player) {
        HourglassTimesManager instance = getInstance(player.level());
        NetworkHelper.sendToClientPlayer(player, new ClientBoundSendHourglassDataPacket(instance.dusts));
    }

    @Override
    protected Map<Identifier, HourglassTimeData> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<Identifier, HourglassTimeData> map = new HashMap<>();

        scanDirectory(manager, LISTER, ForgeHelper.conditionalOps(JsonOps.INSTANCE, registryAccess, this),
                HourglassTimeData.CODEC, map);
        return map;
    }


    @Override
    protected void apply(Map<Identifier, HourglassTimeData> map, ResourceManager resourceManager, ProfilerFiller profiler) {
        dustsMap.clear();
        this.setData(List.copyOf(map.values()));
    }

    public void setData(List<HourglassTimeData> list) {
        this.dusts.clear();
        this.dusts.addAll(list);
    }

    public HourglassTimeData getData(Item item) {
        if (dustsMap.isEmpty()) {
            List<HourglassTimeData> list = new ArrayList<>(dusts);
            list.sort(Comparator.comparing(HourglassTimeData::ordering));
            for (var data : Lists.reverse(list)) {
                this.dusts.add(data);
                data.getItems().forEach(i -> {
                    if (i.value() == Items.AIR) {
                        Supplementaries.error();
                    } else this.dustsMap.put(i.value(), data);
                });
            }
        }

        return dustsMap.getOrDefault(item, HourglassTimeData.EMPTY);
    }


}