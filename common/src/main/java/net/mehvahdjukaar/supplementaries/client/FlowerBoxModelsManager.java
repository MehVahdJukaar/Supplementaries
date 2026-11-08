package net.mehvahdjukaar.supplementaries.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//client side
public class FlowerBoxModelsManager extends SimpleJsonResourceReloadListener<Optional<FlowerBoxModelsManager.FlowerBoxPlant>> {

    private static final FileToIdConverter LISTER = FileToIdConverter.json("flower_box_plants");

    public static final FlowerBoxModelsManager INSTANCE = new FlowerBoxModelsManager();

    private final Map<Item, FlowerBoxPlant> flowers = new IdentityHashMap<>();

    public FlowerBoxModelsManager() {
        super(ForgeHelper.conditionalCodec(FlowerBoxPlant.CODEC), LISTER);
    }

    @Override
    protected void apply(Map<Identifier, Optional<FlowerBoxPlant>> jsonMap, ResourceManager resourceManager, ProfilerFiller profiler) {
        flowers.clear();
        jsonMap.forEach((key, parsed) -> parsed.ifPresent(plant -> {
            for (Item item : plant.seedItems) {
                flowers.put(item, plant);
            }
        }));
    }

    @Nullable
    public Identifier getSpecialFlowerModel(Item i) {
        FlowerBoxModelsManager instance = INSTANCE;
        if (instance == null) return null;
        FlowerBoxPlant flower = instance.flowers.get(i);
        if (flower == null) return null;
        Identifier res;
        if (CommonConfigs.Building.FLOWER_BOX_SIMPLE_MODE.get()) {
            res = flower.tallModel;
            if (res != null) return res;
        }
        res = flower.normalModel;
        return res;
    }

    public record FlowerBoxPlant(List<Item> seedItems, @Nullable Identifier tallModel,
                                 @Nullable Identifier normalModel) {
        public static final Codec<FlowerBoxPlant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                MiscUtils.LENIENT_ITEM_OR_ITEM_LIST.lenientOptionalFieldOf("items", List.of()).forGetter(FlowerBoxPlant::seedItems),
                Identifier.CODEC.optionalFieldOf("big_model").forGetter(f -> Optional.ofNullable(f.tallModel)),
                Identifier.CODEC.optionalFieldOf("small_model").forGetter(f -> Optional.ofNullable(f.normalModel))
        ).apply(instance, FlowerBoxPlant::new));

        private FlowerBoxPlant(List<Item> item, Optional<Identifier> tallModel, Optional<Identifier> normalModel) {
            this(item, tallModel.orElse(null), normalModel.orElse(null));
        }
    }

}
