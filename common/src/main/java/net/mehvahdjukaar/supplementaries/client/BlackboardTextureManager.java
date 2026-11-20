package net.mehvahdjukaar.supplementaries.client;


import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.mehvahdjukaar.moonlight.api.client.model.QuadBatch;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

public class BlackboardTextureManager {

    private static final LoadingCache<BlackboardData, BlackboardVisuals> TEXTURE_CACHE = CacheBuilder.newBuilder()
            .expireAfterAccess(2, TimeUnit.MINUTES)
            .removalListener(i -> {
                BlackboardVisuals value = (BlackboardVisuals) i.getValue();
                if (value != null) {
                    Minecraft.getInstance().execute(value::close);
                }
            })
            .build(new CacheLoader<>() {
                @Override
                public BlackboardVisuals load(BlackboardData key) {
                    return null;
                }
            });

    public static BlackboardVisuals getInstance(BlackboardData key) {
        BlackboardVisuals textureInstance = TEXTURE_CACHE.getIfPresent(key);
        if (textureInstance == null) {
            textureInstance = new BlackboardVisuals(key.getPixelsUnsafe(), key.isGlow());
            TEXTURE_CACHE.put(key, textureInstance);
        }
        return textureInstance;
    }

    public static void closeAll() {
        TEXTURE_CACHE.invalidateAll();
    }

    public static class BlackboardVisuals implements AutoCloseable {
        private static final int WIDTH = 16;
        private static int textureCounter = 0;

        //models for each direction
        private final Map<Direction, QuadBatch> quadsCache = new EnumMap<>(Direction.class);
        private final byte[][] pixels;
        private final boolean glow;
        //he be lazy
        @Nullable
        private DynamicTexture texture;
        @Nullable
        private RenderType renderType;
        @Nullable
        private Identifier textureLocation;

        private BlackboardVisuals(byte[][] pixels, boolean glow) {
            this.pixels = pixels;
            this.glow = glow;
        }

        //helper methods
        private static int getColoredPixel(byte i, int x, int y) {
            int offset = i > 0 ? 16 : 0;
            int tint = BlackboardBlock.colorFromByte(i);
            TextureAtlas textureMap = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            TextureAtlasSprite sprite = textureMap.getSprite(ModTextures.BLACKBOARD_TEXTURE);
            return getTintedColor(sprite, x, y, offset, tint);
        }

        private static int getTintedColor(TextureAtlasSprite sprite, int x, int y, int offset, int tint) {
            if (sprite == null || sprite.contents().getFrameCount() == 0) return -1;
            int tintR = ARGB.blue(tint);
            int tintG = ARGB.green(tint);
            int tintB = ARGB.red(tint);

            int pixel = sprite.contents().originalImage.getPixelABGR(Math.min(sprite.contents().width() - 1, x + offset), Math.min(sprite.contents().height() - 1, y));

            int totalB = ARGB.blue(pixel);
            int totalG = ARGB.green(pixel);
            int totalR = ARGB.red(pixel);
            //image has them inverted
            return ARGB.color(255, totalR * tintR / 255, totalG * tintG / 255, totalB * tintB / 255);
        }

        //cant initialize right away since this texture can be created from worked main tread during model bake since it needs getQuads

        public byte[][] getPixels() {
            return pixels;
        }

        public boolean isGlow() {
            return glow;
        }

        private void initializeTexture() {
            //no need for mipmap, we use block sheet
            this.texture = new DynamicTexture("blackboard", WIDTH, WIDTH, false);
            for (int y = 0; y < pixels.length && y < WIDTH; y++) {
                for (int x = 0; x < pixels[y].length && x < WIDTH; x++) { //getColoredPixel(BlackboardBlock.colorFromByte(pixels[x][y]),x,y)
                    this.texture.getPixels().setPixelABGR(x, y, getColoredPixel(pixels[x][y], x, y));
                }
            }
            this.texture.upload();

            this.textureLocation = Supplementaries.res("dynamic/blackboard_" + textureCounter++);
            Minecraft.getInstance().getTextureManager().register(textureLocation, this.texture);
            this.renderType = RenderTypes.entitySolid(textureLocation);
        }

        @NotNull
        public QuadBatch getOrCreateModel(Direction dir, BiFunction<BlackboardVisuals, Direction, QuadBatch> modelFactory) {
            return quadsCache.computeIfAbsent(dir, d -> modelFactory.apply(this, d));
        }

        @NotNull
        public Identifier getTextureLocation() {
            if (textureLocation == null) {
                //I can only initialize it here since this is guaranteed to be on render thread
                this.initializeTexture();
            }
            return textureLocation;
        }

        @NotNull
        public RenderType getRenderType() {
            if (renderType == null) {
                //I can only initialize it here since this is guaranteed to be on render thread
                this.initializeTexture();
            }
            return renderType;
        }

        //should be called when cache expires
        @Override
        public void close() {
            if (texture != null) this.texture.close();
            if (textureLocation != null) {
                Minecraft.getInstance().getTextureManager().release(textureLocation);
            }
        }
    }
}

