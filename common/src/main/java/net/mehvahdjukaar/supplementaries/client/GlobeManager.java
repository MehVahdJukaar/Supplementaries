package net.mehvahdjukaar.supplementaries.client;


import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.resources.textures.SpriteUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.globe.GlobeData;
import net.mehvahdjukaar.supplementaries.common.utils.Credits;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static net.mehvahdjukaar.supplementaries.reg.ModTextures.*;

public class GlobeManager {

    public static final List<Identifier> TEXTURES = new ArrayList<>();
    private static final Map<String, TextureInstance> TEXTURE_CACHE = Maps.newHashMap();
    private static final Map<String, TextureInstance> SEED_TEXTURE_CACHE = Maps.newHashMap();
    private static final Identifier OVERWORLD_PALETTE = Identifier.withDefaultNamespace("overworld");
    private static final HashMap<Identifier, IntList> DIMENSION_COLORS = new HashMap<>();
    private static final IntList SEPIA_COLORS = new IntArrayList();
    private static final Map<String, GlobeRenderData> NAME_CACHE = new HashMap<>();
    private static final Map<String, Float> MODEL_ID_MAP = new HashMap<>();
    private static int creditsGeneration = -1;

    public static void refreshTextures() {
        TEXTURE_CACHE.clear();
        SEED_TEXTURE_CACHE.clear();
    }

    /**
     * A globe showing a texture generated from an arbitrary seed, for guis that have no level to take the world's from.
     */
    public static GlobeRenderData seededRenderData(long seed) {
        return new SeededData(seed);
    }

    private static TextureInstance getTextureInstance(Level world, boolean sepia) {
        return TEXTURE_CACHE.computeIfAbsent(getTextureIdPerDimension(world, sepia),
                i -> new TextureInstance(world, sepia));
    }

    private static String getTextureIdPerDimension(Level level, boolean sepia) {
        String id = level.dimension().identifier().getPath();
        if (sepia) id = id + "_sepia";
        return id;
    }

    public static GlobeRenderData computeRenderData(boolean sheared, @Nullable Component customName) {
        // credits land on their own thread, usually after the resource reload that built the cache
        if (creditsGeneration != Credits.generation()) recomputeCache();
        if (sheared) {
            return SpecialGlobe.SHEARED;
        } else if (customName != null) {
            var specialGlobe = NAME_CACHE.get(customName.getString().toLowerCase(Locale.ROOT));
            if (specialGlobe != null) return specialGlobe;
        }
        return DEFAULT_DATA;
    }

    @Nullable
    public static GlobeRenderData supporterRenderData(String playerName) {
        if (creditsGeneration != Credits.generation()) recomputeCache();
        String name = playerName.toLowerCase(Locale.ROOT);
        if (!Credits.INSTANCE.globes().containsKey(name)) return null;
        return NAME_CACHE.get(name);
    }

    //for supporter globe item texture
    //Disabled because it requires too much maintenance
    public static Float getNamedGlobeTextureID(String text) {
        return Float.NEGATIVE_INFINITY;
        //return MODEL_ID_MAP.getOrDefault(text.toLowerCase(Locale.ROOT), Float.NEGATIVE_INFINITY);
    }

    /**
     * Refresh colors and textures
     */
    public static void refreshColorsAndTextures(ResourceManager manager) {

        DIMENSION_COLORS.clear();
        int targetColors = 13;

        for (var res : manager.listResources("textures/entity/globes/palettes",
                r -> r.getPath().endsWith(".png")).keySet()) {
            List<Integer> l;
            try {
                l = SpriteUtils.parsePaletteStrip(manager, res, targetColors);
            } catch (Exception e) {
                Supplementaries.LOGGER.error("Failed to read globe palette {}", res, e);
                continue;
            }
            String name = res.getPath();
            name = name.substring(name.lastIndexOf("/") + 1).replace(".png", "");
            if (name.equals("sepia")) {
                SEPIA_COLORS.clear();
                SEPIA_COLORS.addAll(l);
            } else {
                DIMENSION_COLORS.put(Identifier.tryParse(name.replace(".", ":")), new IntArrayList(l));
            }
        }
        if (DIMENSION_COLORS.isEmpty()) {
            Supplementaries.LOGGER.error("Could not find any globe palette in textures/entity/globes/palettes");
        }

        if (SEPIA_COLORS.isEmpty()) {
            Supplementaries.LOGGER.error("Could not find sepia globe palette in textures/entity/globes/palettes");
        }

        recomputeCache();

        refreshTextures();
    }

    private static void recomputeCache() {
        creditsGeneration = Credits.generation();
        NAME_CACHE.clear();
        for (SpecialGlobe type : SpecialGlobe.values()) {
            if (type.keyWords.length == 0) continue;
            if (type.transKeyWord != null && !type.transKeyWord.getString().isEmpty()) {
                NAME_CACHE.put(type.transKeyWord.getString().toLowerCase(Locale.ROOT), type);
            }
            for (String s : type.keyWords) {
                if (!s.isEmpty()) {
                    NAME_CACHE.put(s, type);
                }
            }
        }

        for (var g : Credits.INSTANCE.globes().entrySet()) {
            var path = g.getValue();
            Model model = Model.GLOBE;
            //I should have stopped giving away special model globes from the start... this uglifies everything
            if (path.getPath().contains("globe_wais")) {
                model = Model.SNOW;
            }
            NAME_CACHE.put(g.getKey(), SimpleData.of(model, path));
        }
        TEXTURES.clear();
        Set<Identifier> allTextures = new HashSet<>();
        NAME_CACHE.values().forEach(o -> {
            if (o == DEFAULT_DATA || o == SpecialGlobe.ROUND) return; //skip default data
            Identifier t1 = o.getTexture(false);
            allTextures.add(t1);
            Identifier t2 = o.getTexture(true);
            if (t1 != t2) allTextures.add(t2);
        });
        TEXTURES.addAll(allTextures);
        //DISABLED for now. requires too much maintenance
        //  TEXTURES.sort(Comparator.comparing(Identifier::toString));
        // NAME_CACHE.forEach((key, value) -> MODEL_ID_MAP.put(key, (float) TEXTURES.indexOf(value.texture)));
    }

    // remove this. its very random
    private enum SpecialGlobe implements GlobeRenderData {
        FLAT(Component.translatable("globe.supplementaries.flat"), GLOBE_FLAT_TEXTURE, GLOBE_FLAT_TEXTURE_SEPIA, Model.FLAT,
                "flat", "flat earth"),
        MOON(Component.translatable("globe.supplementaries.moon"), GLOBE_MOON_TEXTURE, GLOBE_MOON_TEXTURE,
                "moon", "luna", "selene", "cynthia"),
        EARTH(Component.translatable("globe.supplementaries.earth"), GLOBE_EARTH_TEXTURE, GLOBE_EARTH_TEXTURE_SEPIA,
                "earth", "terra", "gaia", "gaea", "tierra", "tellus", "terre"),
        SUN(Component.translatable("globe.supplementaries.sun"), GLOBE_SUN_TEXTURE, GLOBE_SUN_TEXTURE,
                "sun", "sol", "helios"),
        SHEARED(Component.literal("sheared"), GLOBE_SHEARED_TEXTURE, GLOBE_SHEARED_SEPIA_TEXTURE,
                Model.SHEARED),
        ROUND(Component.translatable("globe.supplementaries.round"), GLOBE_EARTH_TEXTURE, GLOBE_EARTH_TEXTURE_SEPIA,
                Model.ROUND, "round", "sphere", "spherical"),
        ;

        private final String[] keyWords;
        private final Component transKeyWord;
        private final Identifier texture;
        private final Identifier textureSepia;
        private final Model model;

        SpecialGlobe(Component tr, Identifier texture, Identifier textureSepia, String... key) {
            this(tr, texture, textureSepia, Model.GLOBE, key);
        }

        SpecialGlobe(Component tr, Identifier texture,
                     Identifier textureSepia, Model model, String... keywords) {
            this.keyWords = keywords;
            this.transKeyWord = tr;
            this.texture = texture;
            this.textureSepia = textureSepia;
            this.model = model;
        }

        public @NotNull Identifier getTexture(boolean sepia) {
            if (this == ROUND) {
                return DEFAULT_DATA.getTexture(sepia);
            }
            return sepia ? this.textureSepia : this.texture;
        }

        @Override
        public Model getModel(boolean sepia) {
            return this.model;
        }
    }

    public enum Model {
        GLOBE, FLAT, SNOW, SHEARED, ROUND
    }

    private static class TextureInstance implements AutoCloseable {
        private final Identifier textureLocation;
        private final DynamicTexture texture;
        private final Identifier dimensionId;
        private final boolean sepiaColored;

        private TextureInstance(Level world, boolean sepia) {
            this(world.dimension().identifier(), ModData.GLOBE_DATA.getData(world), sepia,
                    "globe/" + world.dimension().identifier().toString().replace(":", "_") + (sepia ? "_sepia" : ""));
        }

        private TextureInstance(Identifier palette, @Nullable GlobeData data, boolean sepia, String name) {
            this.sepiaColored = sepia;
            this.dimensionId = palette;
            //TODO: mipmap is a sampler thing now, do it in render type or something
            this.texture = new DynamicTexture("globe", 32, 16, false);
            this.updateTexture(data);
            this.textureLocation = Supplementaries.res("dynamic/" + name);
            Minecraft.getInstance().getTextureManager().register(this.textureLocation, this.texture);
        }

        private static int getRGBA(byte b, Identifier dimension, boolean sepia) {
            if (sepia) return SEPIA_COLORS.getInt(b);
            IntList l = DIMENSION_COLORS.getOrDefault(dimension, DIMENSION_COLORS.get(Identifier.withDefaultNamespace("overworld")));
            if (l != null) {
                return l.getInt(b);
            }
            return 1;
        }

        private void updateTexture(@Nullable GlobeData data) {
            if (data == null) return;

            for (int i = 0; i < 16; ++i) {
                for (int j = 0; j < 32; ++j) {
                    this.texture.getPixels().setPixelABGR(j, i, -13061505);
                }
            }
            int width = data.getTextureWidth();
            int height = data.getTextureHeight();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    this.texture.getPixels().setPixelABGR(x, y,
                            getRGBA(data.getPixel(x, y), this.dimensionId, this.sepiaColored));
                }
            }
            this.texture.upload();
        }

        @Override
        public void close() {
            this.texture.close();
            Minecraft.getInstance().getTextureManager().release(textureLocation);
        }
    }

    private record SeededData(long seed) implements GlobeRenderData {

        @Override
        public Model getModel(boolean sepia) {
            return Model.GLOBE;
        }

        @Override
        public @NotNull Identifier getTexture(boolean sepia) {
            String id = (sepia ? "sepia_" : "") + Long.toHexString(this.seed);
            return SEED_TEXTURE_CACHE.computeIfAbsent(id, i -> new TextureInstance(OVERWORLD_PALETTE,
                    GlobeData.createFromSeed(this.seed), sepia, "globe/seed_" + i)).textureLocation;
        }
    }

    private record SimpleData(Model model, @NotNull Identifier texture) implements GlobeRenderData {

        public static SimpleData of(Model model, @NotNull Identifier texture) {
            return new SimpleData(model, texture);
        }

        @Override
        public Model getModel(boolean sepia) {
            return model;
        }

        @Override
        public @NotNull Identifier getTexture(boolean sepia) {
            return texture;
        }
    }

    //random globe
    public static final GlobeRenderData DEFAULT_DATA = new GlobeRenderData() {
        @Override
        public Model getModel(boolean sepia) {
            return Model.GLOBE;
        }

        @Override
        public @NotNull Identifier getTexture(boolean sepia) {
            if (!ClientConfigs.Blocks.GLOBE_RANDOM.get()) {
                return SpecialGlobe.EARTH.getTexture(sepia);
            }
            Level level = Minecraft.getInstance().level;
            if (level == null) {
                return GLOBE_EARTH_TEXTURE;
            }
            return getTextureInstance(level, sepia).textureLocation;
        }

    };
}

