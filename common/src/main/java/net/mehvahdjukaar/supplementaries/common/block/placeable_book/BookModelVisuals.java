package net.mehvahdjukaar.supplementaries.common.block.placeable_book;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.moonlight.api.util.math.colors.HSLColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.HSVColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.mehvahdjukaar.supplementaries.client.renderers.color.ColorHelper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//client
public record BookModelVisuals(ModelResourceLocation model, HSVColor color, float hueShift, boolean hasGlint, boolean dyeable) {

    public static final Codec<Either<Integer, DyeColor>> COLOR_CODEC = Codec.either(ColorUtils.CODEC, DyeColor.CODEC);
    private static final Codec<Either<Integer, DyeColor>> DYEABLE_COLOR_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            COLOR_CODEC.fieldOf("dyeable_default").forGetter(c -> c)
    ).apply(instance, c -> c));
    public static final Codec<BookModelVisuals> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.xmap(RenderUtil::getStandaloneModelLocation, ModelResourceLocation::id)
                    .fieldOf("model").forGetter(BookModelVisuals::model),
            Codec.either(COLOR_CODEC, DYEABLE_COLOR_CODEC).optionalFieldOf("color", Either.left(Either.left(-1)))
                    .forGetter(b -> {
                        var rgb = Either.<Integer, DyeColor>left(b.color.asRGB().toInt());
                        return b.dyeable ? Either.right(rgb) : Either.left(rgb);
                    }),
            Codec.FLOAT.optionalFieldOf("neighbor_hue_shift", 1f).forGetter(b -> b.hueShift),
            Codec.BOOL.optionalFieldOf("has_glint", false).forGetter(BookModelVisuals::hasGlint)
    ).apply(instance, (model, color, hueShift, glint) -> {
        boolean dyeable = color.right().isPresent();
        return color.map(c -> c, c -> c).map(
                integer -> new BookModelVisuals(model, integer, hueShift, glint, dyeable),
                dyeColor -> new BookModelVisuals(model, dyeColor, hueShift, glint, dyeable));
    }));

    public BookModelVisuals(ModelResourceLocation res, int color, float hueShift, boolean hasGlint) {
        this(res, color, hueShift, hasGlint, false);
    }

    public BookModelVisuals(ModelResourceLocation res, int color, float hueShift, boolean hasGlint, boolean dyeable) {
        this(res, new RGBColor(color).asHSV(), hueShift, hasGlint, dyeable);
    }

    public BookModelVisuals(ModelResourceLocation res, DyeColor color, float hueShift, boolean hasGlint, boolean dyeable) {
        this(res, color.getTextureDiffuseColor(), hueShift, hasGlint, dyeable);
    }

    //quads with tint index 0 get this
    public int tintColor() {
        return 0xFF000000 | color.asRGB().toInt();
    }

    public BookModelVisuals forStack(ItemStack stack) {
        if (!dyeable || !stack.has(DataComponents.DYED_COLOR)) return this;
        int rgb = DyedItemColor.getOrDefault(stack, -1);
        return new BookModelVisuals(model, rgb, hueShift, hasGlint, true);
    }

    //this could be redone
//I think it allows darker non-saturated colors to have higher color shift
    private static float getAllowedHueShift(HSVColor color) {
        float v = color.value();
        float minAngle = 70 / 360f;
        float addAngle = 65 / 360f;
        return minAngle + addAngle * (1 - v);
    }

    // if it ain't broke, don't fix it?
    private static float getLegacyAllowedHueShift(HSLColor color) {
        float l = color.lightness();
        float s = ColorHelper.normalizeHSLSaturation(color.saturation(), l);
        float minAngle = 90 / 360f;
        float addAngle = 65 / 360f;
        float distLightSq = 2;//(s * s) + (1 - l) * (1 - l);
        float distDarkSq = ((s * s) + (l * l));
        float distSq = Math.min(1, Math.min(distDarkSq, distLightSq));
        return minAngle + (1 - distSq) * addAngle;
    }


    /*
    public BookType create(String texture, int rgb, float angle, boolean hasGlint, ItemPredicate predicate) {
        var col = new RGBColor(rgb).asHSV();
        float hueShift;
        if (angle < 0) hueShift = getLegacyAllowedHueShift(col.asHSL());
        else hueShift = Math.max(1, angle);

        return new BookType(texture, col.color(), hueShift, hasGlint, predicate);
    }

    public BookType(DyeColor color, float angle, boolean enchanted) {
        this(color.getName(), color.getTextureDiffuseColor(), angle, enchanted, null);
    }

    public BookType(DyeColor color) {
        this(color, -1, false);
    }

    public BookType(String name, int rgb, boolean enchanted) {
        this(name, rgb, -1, enchanted, null);
    }
*/

    public boolean looksGoodNextTo(BookModelVisuals other) {
        float diff = Math.abs(Mth.degreesDifference(this.color.hue() * 360, other.color.hue() * 360) / 360);
        return diff < (other.hueShift + this.hueShift) / 2f;
    }


    public record VariantModelList(DataComponentMap itemComponents, List<ResourceLocation> hasComponents,
                                   List<String> requiredMods, List<BookModelVisuals> models) {

        private static final Codec<VariantModelList> CODEC = RecordCodecBuilder.<VariantModelList>create(instance -> instance.group(
                        DataComponentMap.CODEC.optionalFieldOf("item_components", DataComponentMap.EMPTY).forGetter(VariantModelList::itemComponents),
                        ResourceLocation.CODEC.listOf().optionalFieldOf("has_components", List.of()).forGetter(VariantModelList::hasComponents),
                        Codec.STRING.listOf().optionalFieldOf("required_mods", List.of()).forGetter(VariantModelList::requiredMods),
                        BookModelVisuals.CODEC.listOf().fieldOf("models").forGetter(VariantModelList::models)
                ).apply(instance, VariantModelList::new))
                .validate(v -> {
                    if (v.models.isEmpty()) {
                        return DataResult.error(() -> "VariantModelList must have at least one model");
                    }
                    return DataResult.success(v);
                });

        public static final Codec<List<VariantModelList>> LIST_CODEC = VariantModelList.CODEC.listOf()
                .xmap(VariantModelList::withoutMissingMods, l -> l).fieldOf("variants").codec();

        private static List<VariantModelList> withoutMissingMods(List<VariantModelList> all) {
            List<VariantModelList> ret = new ArrayList<>();
            for (var v : all) {
                if (v.requiredMods.stream().allMatch(PlatHelper::isModLoaded)) ret.add(v);
            }
            return ret;
        }

        public boolean matchesComponents(DataComponentMap other) {
            for (ResourceLocation id : this.hasComponents) {
                var type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(id);
                if (type == null || !other.has(type)) return false;
            }
            //check if all the keys in our component maps are present and same in the other
            for (TypedDataComponent<?> entry : this.itemComponents) {
                var type = entry.type();
                var otherValue = other.get(type);
                var myValue = entry.value();
                if (!Objects.equals(myValue, otherValue)) {
                    return false;
                }
            }
            return true;
        }
    }
}
