package net.mehvahdjukaar.supplementaries.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.util.Util;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;

public class ModMaterials {
    public static final Identifier SIGN_SHEET = Identifier.withDefaultNamespace("textures/atlas/signs.png");
    public static final Identifier BANNER_SHEET = Identifier.withDefaultNamespace("textures/atlas/banner_patterns.png");

    //materials
    public static final SpriteId CLOCK_HAND = new SpriteId(TextureAtlas.LOCATION_BLOCKS, ModTextures.CLOCK_HAND_TEXTURE);
    public static final SpriteId FISHIES = new SpriteId(TextureAtlas.LOCATION_BLOCKS, ModTextures.FISHIES_TEXTURE);
    public static final SpriteId BLACKBOARD_OUTLINE = new SpriteId(LOCATION_BLOCKS, ModTextures.BLACKBOARD_GRID);
    public static final SpriteId BELLOWS_MATERIAL = new SpriteId(LOCATION_BLOCKS, ModTextures.BELLOWS_TEXTURE);
    public static final SpriteId BUBBLE_BLOCK_MATERIAL = new SpriteId(LOCATION_BLOCKS, ModTextures.BUBBLE_BLOCK_TEXTURE);
    public static final SpriteId BLACKBOARD_WHITE = new SpriteId(LOCATION_BLOCKS, ModTextures.BLACKBOARD_WHITE_TEXTURE);
    public static final SpriteId BLACKBOARD_BLACK = new SpriteId(LOCATION_BLOCKS, ModTextures.BLACKBOARD_BLACK_TEXTURE);
    public static final SpriteId SAND_MATERIAL = new SpriteId(LOCATION_BLOCKS, ModTextures.SAND_TEXTURE);
    public static final SpriteId CANNON_MATERIAL = new SpriteId(LOCATION_BLOCKS, ModTextures.CANNON_TEXTURE);
    public static final SpriteId CANNON_LOADED_MATERIAL = new SpriteId(LOCATION_BLOCKS, ModTextures.CANNON_LOADED_TEXTURE);
    public static final SpriteId CANNON_LIT_MATERIAL = new SpriteId(LOCATION_BLOCKS, ModTextures.CANNON_LIT_TEXTURE);
    public static final SpriteId BOOK_GLINT_MATERIAL = new SpriteId(LOCATION_BLOCKS, Supplementaries.res("block/books/book_enchanted"));
    public static final SpriteId CANNON_TARGET_MATERIAL = new SpriteId(LOCATION_BLOCKS, Supplementaries.res("block/cannon_target"));
    public static final SpriteId CANNON_TARGET_RED_MATERIAL = new SpriteId(LOCATION_BLOCKS, Supplementaries.res("block/cannon_target_charging"));
    public static final SpriteId WIND_VANE_MATERIAL = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Supplementaries.res("block/wind_vane"));
    public static final SpriteId PIGNATA_MATERIAL = new SpriteId(LOCATION_BLOCKS, Supplementaries.res("block/pignata"));
    public static final Map<DyeColor, SpriteId> BUNTING_MATERIAL =
            Arrays.stream(DyeColor.values()).collect(Collectors.toMap(Function.identity(),
                    c -> new SpriteId(TextureAtlas.LOCATION_BLOCKS,
                            Supplementaries.res("block/buntings/bunting_" + c.getName()))));

    public static final Function<BannerPattern, SpriteId> FLAG_MATERIALS = Util.memoize(pattern ->
            new SpriteId(BANNER_SHEET, Supplementaries.res("entity/banner/flags/" + pattern.assetId()
                    .toShortLanguageKey().replace(":", "/").replace(".", "/"))
            ));
    public static final SpriteId FLAG_BASE_MATERIAL = new SpriteId(BANNER_SHEET, Supplementaries.res("entity/banner/flags/base"));


    private static final Cache<Identifier, SpriteId> CACHED_MATERIALS = CacheBuilder.newBuilder()
            .expireAfterAccess(2, TimeUnit.MINUTES)
            .build();

    //first one is what it shows
    @Nullable
    public static SpriteId getFlagMaterialForPatternItem(ItemStack stack) {
        HolderSet<BannerPattern> patterns = stack.get(DataComponents.PROVIDES_BANNER_PATTERNS);
        if (patterns == null) {
            return null;
        }
        for (var h : patterns) {
            return FLAG_MATERIALS.apply(h.value());
        }
        return null;
    }

    //cached materials
    public static SpriteId get(Identifier bockTexture) {
        try {
            return CACHED_MATERIALS.get(bockTexture, () -> new SpriteId(TextureAtlas.LOCATION_BLOCKS, bockTexture));
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

}
