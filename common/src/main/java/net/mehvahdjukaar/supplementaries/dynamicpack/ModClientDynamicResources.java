package net.mehvahdjukaar.supplementaries.dynamicpack;

import com.google.gson.JsonObject;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.misc.IProgressTracker;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.StaticResource;
import net.mehvahdjukaar.moonlight.api.resources.assets.LangBuilder;
import net.mehvahdjukaar.moonlight.api.util.TextHelper;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynamicClientResourceProvider;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.mehvahdjukaar.moonlight.api.resources.textures.*;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.BlackboardTextureManager;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.TextUtils;
import net.mehvahdjukaar.supplementaries.client.renderers.SlimedRenderTypes;
import net.mehvahdjukaar.supplementaries.client.renderers.color.ColorHelper;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsClient;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.reg.ModConstants;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;


public class ModClientDynamicResources extends DynamicClientResourceProvider {

    public ModClientDynamicResources() {
        super(Supplementaries.res("generated_pack"),
                ClientConfigs.General.DYNAMIC_ASSETS_GEN_MODE.get().toStrategy());
    }

    private static TextureImage createWaySignItemTexture(ResourceManager manager,
                                                         WoodType wood, Respriter respriter)
            throws IOException {
        Item signItem = wood.getItemOfThis("sign");
        if (signItem != null) {
            try (TextureImage vanillaSign = TextureImage.open(manager,
                    RPUtils.findFirstItemTextureLocation(manager, signItem));
                 TextureImage signMask = TextureImage.open(manager,
                         Supplementaries.res("item/way_signs/sign_board_mask"))) {

                List<Palette> targetPalette = Palette.fromAnimatedImage(vanillaSign, signMask);
                try (TextureImage scribbles = recolorFromVanilla(manager, vanillaSign,
                        Supplementaries.res("item/way_signs/sign_scribbles_mask"),
                        Supplementaries.res("item/way_signs/scribbles_template"))) {
                    TextureImage newImage = respriter.recolor(targetPalette);
                    boolean wasOpen = newImage.isAllocated();
                    TextureOps.applyOverlay(newImage, scribbles);
                    if (wasOpen && !newImage.isAllocated()) {
                        throw new RuntimeException("Texture was closed during overlay application");
                    }
                    return newImage;
                } catch (Exception e) {
                    Supplementaries.LOGGER.error("Failed to apply sign scribbles overlay for {} : ", wood, e);
                }
            }
        }
        //if it failed use plank one
        try (TextureImage plankPalette = TextureImage.open(manager,
                RPUtils.findFirstBlockTextureLocation(manager, wood.planks))) {
            Palette targetPalette = SpriteUtils.extrapolateWoodItemPalette(plankPalette);
            return respriter.recolor(targetPalette);
        }
    }
    //-------------resource pack dependant textures-------------

    private static void generateTagTranslations() {
        JsonObject jo = new JsonObject();
        for (var e : ModServerDynamicResources.TAG_TRANSLATION_HACK.entrySet()) {
            Identifier id = e.getKey();
            if (id.getNamespace().equals("supplementaries")) {
                String path = id.getPath();
                path = path.replace("tags/", "").replace(".json", "");
                String tr = path.substring(path.lastIndexOf("/") + 1);
                jo.addProperty("supplementaries:" + path, TextHelper.getReadableName(tr));
            }
        }
    }

    /**
     * helper method.
     * recolors the template image with the color grabbed from the given image restrained to its mask, if possible
     */
    @Nullable
    private static TextureImage recolorFromVanilla(ResourceManager manager,
                                                   TextureImage vanillaTexture,
                                                   Identifier vanillaMask,
                                                   Identifier templateTexture) {
        try (TextureImage scribbleMask = TextureImage.open(manager, vanillaMask);
             TextureImage template = TextureImage.open(manager, templateTexture)) {
            Respriter respriter = Respriter.of(template);
            Palette palette = Palette.fromImage(vanillaTexture, scribbleMask);
            return respriter.recolor(palette);
        } catch (Exception ignored) {
        }
        return null;
    }

    @Override
    public boolean canUseExternalResourcePacks() {
        return ClientConfigs.CONFIG_HOLDER != null && ClientConfigs.General.USE_EXTERNAL_RESOURCE_PACK.get();
    }

    @Override
    protected Collection<String> gatherSupportedNamespaces() {
        return List.of("minecraft");
    }

    @Override
    public boolean needsToRegenerate() {
        return super.needsToRegenerate() || PlatHelper.isDev();
    }

    @Override
    public void reload(ResourceManager manager, IProgressTracker reporter) {
        //need this here for reasons I forgot
        MapTintColorsClient.clearColorCache();
        SlimedRenderTypes.clearRenderTypeCache();
        BlackboardTextureManager.closeAll();

        super.reload(manager, reporter);

        GlobeManager.refreshColorsAndTextures(manager);
        ColorHelper.refreshBubbleColors(manager);
        TextUtils.clearCachedTexts();
    }

    @Override
    public void regenerateDynamicAssets(Consumer<ResourceGenTask> executor) {
        //generateTagTranslations();
        executor.accept((manager, sink) -> {

            addHeads(manager, sink);
            addRopeArrowModel(manager, sink);
            addTatteredBook(manager, sink);
            addMissingFlagPatterns(manager, sink);
            //addGlobeItemModels(manager, sink);
            moveGates(manager, sink);
            MojangNeedsToAddMoreCopper.run(manager, sink);

        });

        executor.accept(this::addWaySignsAssets);
        executor.accept(this::addBoatTextures);
    }

    private void moveGates(ResourceManager manager, ResourceSink sink) {
        if (CompatHandler.QUARK && !CommonConfigs.Building.GOLD_BARS_ENABLED.get()) {
            sink.copyResource(manager, ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_bottom_old")),
                    ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_bottom")), false);
            sink.copyResource(manager, ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_top_old")),
                    ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_top")), false);
        }

        if (MiscUtils.getFestivity().isChristmas()) {
            sink.copyResource(manager, ResType.ITEM_TEXTURES.getPath(Supplementaries.res("party_hat")),
                    ResType.ITEM_TEXTURES.getPath(Supplementaries.res("party_hat_christmas")), false);
        }
    }

    private void addMissingFlagPatterns(ResourceManager manager, ResourceSink sink) {

        var textures = manager.listResources("textures/entity/banner", resourceLocation ->
                resourceLocation.getPath().endsWith(".png") && !resourceLocation.getPath()
                        .replace("textures/entity/banner/", "").contains("/"));
        TextureCollager collager = TextureCollager.builder(64, 64, 32, 16)
                .copyFrom(3, 13, 16, 16)
                .to(6, 2, 12, 12)
                .bilinearScaling()
                .build();
        for (Identifier id : textures.keySet()) {
            String namespace = id.getNamespace();
            if (namespace.equals("minecraft")) continue;
            String name = id.getPath().replace("textures/entity/banner/", "");
            Identifier newPath = Supplementaries.res("entity/banner/flags/"
                    + id.getNamespace() + "/" + name.substring(0, name.length() - 4));
            sink.addTextureUnlessPresent(manager, newPath, () -> {
                try (TextureImage oldText = TextureImage.open(manager, id.withPath(p -> p.replace("textures/", "")))) {
                    TextureImage newImage = TextureOps.createScaled(oldText, 0.5f, 0.25f);
                    newImage.clear();
                    collager.apply(oldText, newImage);
                    return newImage;

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private void addWaySignsAssets(ResourceManager manager, ResourceSink sink) {
        {
            StaticResource spItemModel = StaticResource.getOrThrow(manager,
                    ResType.ITEM_MODELS.getPath(Supplementaries.res("way_sign_oak")));
            StaticResource spBlockModel = StaticResource.getOrThrow(manager,
                    ResType.MODELS.getPath(Supplementaries.res("special_models/block/way_signs/way_sign_oak")));
            StaticResource def = StaticResource.getOrThrow(manager,
                    ResType.ITEMS.getPath(Supplementaries.res("way_sign_oak")));
            ModRegistry.WAY_SIGN_ITEMS.forEach((wood, sign) -> {
                if (wood == VanillaWoodTypes.OAK) return;
                String id = Utils.getID(sign).getPath();
                //langBuilder.addEntry(sign, wood.getVariantReadableName("way_sign"));

                try {
                    sink.addSimilarJsonResource(manager, spItemModel, "way_sign_oak", id);
                    sink.addSimilarJsonResource(manager, spBlockModel, "way_sign_oak", id);
                    sink.addSimilarJsonResource(manager, def, "way_sign_oak", id);
                } catch (Exception e) {
                    Supplementaries.LOGGER.error("Failed to generate sign post models for {} : ", sign, e);
                }
            });
        }

        //way signs posts item textures
        try (TextureImage template = TextureImage.open(manager,
                Supplementaries.res("item/way_signs/template"))) {

            Respriter respriter = Respriter.of(template);

            ModRegistry.WAY_SIGN_ITEMS.forEach((wood, sign) -> {
                if (wood == VanillaWoodTypes.OAK) return;
                Identifier textureRes = Supplementaries.res("item/way_signs/" + Utils.getID(sign).getPath());
                sink.addTextureUnlessPresent(manager, textureRes, () ->
                        createWaySignItemTexture(manager, wood, respriter));
            });
        } catch (Exception ex) {
            Supplementaries.LOGGER.error("Could not generate any Sign Post item texture : ", ex);
        }

        //sign posts block textures
        try (TextureImage template = TextureImage.open(manager,
                Supplementaries.res("block/way_signs/way_sign_oak"))) {

            Respriter respriter = Respriter.of(template);

            ModRegistry.WAY_SIGN_ITEMS.forEach((wood, sign) -> {
                if (wood == VanillaWoodTypes.OAK) return;
                var textureRes = Supplementaries.res("block/way_signs/" + Utils.getID(sign).getPath());
                sink.addTextureUnlessPresent(manager, textureRes, () -> {
                    try (TextureImage plankTexture = TextureImage.open(manager,
                            RPUtils.findFirstBlockTextureLocation(manager, wood.planks))) {
                        Palette palette = Palette.fromImage(plankTexture);
                        return respriter.recolor(palette);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            });
        } catch (Exception ex) {
            Supplementaries.LOGGER.error("Could not generate any Way Sign block texture : ", ex);
        }
    }

    private void addTatteredBook(ResourceManager manager, ResourceSink sink) {
        if (CommonConfigs.Tools.ANTIQUE_INK_ENABLED.get()) {
            JsonObject antique = new JsonObject();
            antique.addProperty("property", "minecraft:has_component");
            antique.addProperty("component", "supplementaries:antique_ink");
            wrapItemModel(manager, sink, "written_book", antique, "item/written_book_tattered");
            wrapItemModel(manager, sink, "filled_map", antique, "item/antique_map");
        }
    }

    private void addRopeArrowModel(ResourceManager manager, ResourceSink sink) {
        if (CommonConfigs.Tools.ROPE_ARROW_ENABLED.get()) {
            JsonObject loaded = new JsonObject();

            loaded.addProperty("property", "supplementaries:rope_arrow_loaded");
            wrapItemModel(manager, sink, "crossbow", loaded, "item/crossbow_rope_arrow");
        }
    }

    //this wraps whatever definition is there so we play nice with other packs. TODO: think about addong to moonlight lib
    private static void wrapItemModel(ResourceManager manager, ResourceSink sink, String item, JsonObject condition,
                                      String modelOnTrue) {
        Identifier id = Identifier.withDefaultNamespace(item);
        try (var stream = manager.getResourceOrThrow(ResType.ITEMS.getPath(id)).open()) {
            JsonObject old = RPUtils.deserializeJson(stream).getAsJsonObject("model");

            JsonObject onTrue = new JsonObject();
            onTrue.addProperty("type", "minecraft:model");
            onTrue.addProperty("model", Identifier.withDefaultNamespace(modelOnTrue).toString());
            if (old.has("tints")) onTrue.add("tints", old.get("tints"));


            JsonObject wrapped = condition.deepCopy();
            wrapped.addProperty("type", "minecraft:condition");
            wrapped.add("on_true", onTrue);
            wrapped.add("on_false", old);
            JsonObject root = new JsonObject();
            root.add("model", wrapped);
            sink.addItemModelDefinition(id, root);
        } catch (Exception e) {
            Supplementaries.LOGGER.error("Failed to add custom model to {} : ", id, e);
        }
    }

    private void addHeads(ResourceManager manager, ResourceSink sink) {
        if (CommonConfigs.Redstone.ENDERMAN_HEAD_ENABLED.get() && ClientConfigs.Tweaks.HEAD_VANILLA.get()) {
            try (TextureImage text = TextureImage.open(manager, Identifier.withDefaultNamespace("entity/enderman/enderman"));
                 TextureImage eyeText = TextureImage.open(manager, Identifier.withDefaultNamespace("entity/enderman/enderman_eyes"))) {
                sink.addTexture(Supplementaries.res("entity/enderman_head"), text);
                sink.addTexture(Supplementaries.res("entity/enderman_head_eyes"), eyeText);
            } catch (Exception ignored) {
            }
        }
        if (CommonConfigs.Building.SPIDER_HEAD_ENABLED.get() && ClientConfigs.Tweaks.HEAD_VANILLA.get()) {
            try (TextureImage text = TextureImage.open(manager, Identifier.withDefaultNamespace("entity/spider/spider"));
                 TextureImage eyeText = TextureImage.open(manager, Identifier.withDefaultNamespace("entity/spider_eyes"))) {
                sink.addTexture(Supplementaries.res("entity/spider_head"), text);
                sink.addTexture(Supplementaries.res("entity/spider_head_eyes"), eyeText);
            } catch (Exception ignored) {
            }
        }
    }

    public void addBoatTextures(ResourceManager manager, ResourceSink sink) {
        StaticResource itemModel = StaticResource.getOrLog(manager,
                ResType.ITEM_MODELS.getPath(Supplementaries.res("cannon_boat_oak")));
        StaticResource itemDef = StaticResource.getOrLog(manager,
                ResType.ITEMS.getPath(Supplementaries.res("cannon_boat_oak")));

        ModRegistry.CANNON_BOAT_ITEMS.forEach((wood, sled) -> {
            if (wood == VanillaWoodTypes.OAK) return;
            try {
                String id = wood.getVariantId(ModConstants.cannonBoatBaseName(wood));
                sink.addSimilarJsonResource(manager, itemModel, "cannon_boat_oak", id);
                sink.addSimilarJsonResource(manager, itemDef, "cannon_boat_oak", id);
            } catch (Exception ex) {
                Supplementaries.LOGGER.error("Failed to generate Cannon Boat item model for {} : {}", sled, ex);
            }
        });

        //entity textures
        try (TextureImage template = TextureImage.open(manager, Identifier.withDefaultNamespace("entity/boat/oak"));
             TextureImage bambooTemplate = TextureImage.open(manager, Identifier.withDefaultNamespace("entity/boat/bamboo"))) {

            Respriter respriter = Respriter.of(template);
            Respriter respriter2 = Respriter.of(bambooTemplate);

            //unfortunately theres no programmatic way to get all boat textures of a given boat. also because entities might be for multiple wod types. we can only generate them from scratc
            ModRegistry.CANNON_BOAT_ITEMS.forEach((wood, sled) -> {
                if (wood == VanillaWoodTypes.OAK) return;
                Identifier textureRes = Supplementaries.res("entity/cannon_boat/" + wood.getTexturePath());

                sink.addTextureUnlessPresent(manager, textureRes, () -> {
                    try (TextureImage plankTexture = TextureImage.open(manager,
                            RPUtils.findFirstBlockTextureLocation(manager, wood.planks))) {
                        //Palette targetPalette = SpriteUtils.extrapolateWoodItemPalette(plankTexture);
                        Palette targetPalette = Palette.fromImage(plankTexture);
                        //TextureImage newImage = respriter.recolorWithAnimationOf(plankTexture);
                        Respriter r = wood.isBambooLike() ? respriter2 : respriter;
                        return r.recolor(targetPalette);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });


            });
        } catch (Exception ex) {
            Supplementaries.LOGGER.error("Could not generate any sled entity texture : ", ex);
        }

        //item textures
        try (TextureImage template = TextureImage.open(manager, Supplementaries.res("item/cannon_boat/cannon_boat_oak"));
             TextureImage boatMask = TextureImage.open(manager, Supplementaries.res("item/cannon_boat/mask"))) {

            Palette palette = Palette.fromImage(template, boatMask);
            Respriter respriter = Respriter.ofPalette(template, palette);

            ModRegistry.CANNON_BOAT_ITEMS.forEach((wood, boat) -> {
                if (wood == VanillaWoodTypes.OAK) return;
                Identifier textureRes = Supplementaries.res("item/cannon_boat/" + Utils.getID(boat).getPath());
                sink.addTextureUnlessPresent(manager, textureRes, () ->
                        createBoatItemTexture(manager, wood, respriter));
            });
        } catch (Exception ex) {
            Supplementaries.LOGGER.error("Could not generate any Cannon Boat item texture : ", ex);
        }
    }

    private @Nullable TextureImage createBoatItemTexture(ResourceManager manager, WoodType wood,
                                                         Respriter respriter) {
        TextureImage newImage = null;
        Item boat = wood.getItemOfThis("boat");
        if (boat != null) {
            try (TextureImage vanillaBoat = TextureImage.open(manager,
                    RPUtils.findFirstItemTextureLocation(manager, boat))) {

                Palette targetPalette = Palette.fromImage(vanillaBoat);
                newImage = respriter.recolor(targetPalette);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        //if it failed use plank one
        if (newImage == null) {
            try (TextureImage plankPalette = TextureImage.open(manager,
                    RPUtils.findFirstBlockTextureLocation(manager, wood.planks))) {
                Palette targetPalette = SpriteUtils.extrapolateWoodItemPalette(plankPalette);
                newImage = respriter.recolor(targetPalette);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return newImage;
    }


            /*
    private void addGlobeItemModels(ResourceManager manager, ResourceSink sink) {
        sink.appendModelOverride(manager, sink, Supplementaries.res("globe"), e -> {
            int i = 0;
            for (var text : GlobeManager.TEXTURES) {
                String name = text.getPath().split("/")[3].split("\\.")[0];
                e.add(new ItemOverride(Supplementaries.res("item/" + name),
                        List.of(new ItemOverride.Predicate(Supplementaries.res("type"), i))));
                i++;
                sink.addItemModel(Supplementaries.res(name), JsonParser.parseString(
                        """
                                {
                                    "parent": "item/generated",
                                    "textures": {
                                        "layer0": "supplementaries:item/globes/""" + name + "\"" +
                                """
                                            }
                                        }
                                        """));
            }

        });
    }*/

    //TODO: invert scribble color if sign is darker than them

    @Override
    public void addDynamicTranslations(AfterLanguageLoadEvent lang) {
        MojangNeedsToAddMoreCopper.runTranslations(lang);
        ModRegistry.WAY_SIGN_ITEMS.forEach((type, item) ->
                LangBuilder.addDynamicEntry(lang, "item.supplementaries.way_sign", type, item));
        ModRegistry.CANNON_BOAT_ITEMS.forEach((type, item) ->
                LangBuilder.addDynamicEntry(lang, "item.supplementaries." + ModConstants.cannonBoatBaseName(type), type, item));

        String bambooSpikes = lang.getEntry("item.supplementaries.bamboo_spikes_tipped.effect");
        if (bambooSpikes == null) return;
        for (var p : BuiltInRegistries.POTION) {
            String key = "item.supplementaries.bamboo_spikes_tipped.effect." + p.name();
            String arrowName = lang.getEntry("item.minecraft.tipped_arrow.effect." + p.name());
            if (arrowName == null) {
                lang.addEntry(key, String.format(bambooSpikes, TextHelper.getReadableName(Utils.getID(p).getPath())));
            } else lang.addEntry(key, String.format(bambooSpikes,
                    TextHelper.getReadableName(arrowName.toLowerCase(Locale.ROOT)
                            .replace("arrow of ", ""))));
        }


    }


}
