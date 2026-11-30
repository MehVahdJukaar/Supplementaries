package net.mehvahdjukaar.supplementaries.reg;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.mehvahdjukaar.moonlight.api.client.CoreShaderContainer;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigScreenExtensions;
import net.mehvahdjukaar.moonlight.api.client.model.NestedModelLoader;
import net.mehvahdjukaar.moonlight.api.client.renderer.FallingBlockRendererGeneric;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.util.CartographyTableHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.FlowerBoxModelsManager;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.MobHeadShadersManager;
import net.mehvahdjukaar.supplementaries.client.block_models.*;
import net.mehvahdjukaar.supplementaries.client.particles.*;
import net.mehvahdjukaar.supplementaries.client.renderers.color.*;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.*;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.JarredHeadLayer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.JarredModel;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PickleModel;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.PartyHatLayer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.QuiverLayer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.SlimedLayer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.EndermanSkullModel;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.HatStandModel;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.PlundererModel;
import net.mehvahdjukaar.supplementaries.client.renderers.items.*;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.*;
import net.mehvahdjukaar.supplementaries.client.screens.*;
import net.mehvahdjukaar.supplementaries.client.screens.widgets.GlobeShowcaseWidget;
import net.mehvahdjukaar.supplementaries.client.tooltip.*;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManagerClient;
import net.mehvahdjukaar.supplementaries.common.block.tiles.TrappedPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.VariableSizeContainerMenu;
import net.mehvahdjukaar.supplementaries.common.items.AntiqueInkItem;
import net.mehvahdjukaar.supplementaries.common.items.SlingshotItem;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.mehvahdjukaar.supplementaries.common.items.components.QuiverContent;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.BannerPatternTooltip;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.PaintingTooltip;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.SherdTooltip;
import net.mehvahdjukaar.supplementaries.common.misc.map_markers.client.ModMapMarkersClient;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.AmendmentsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.CompatHandlerClient;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ClientRegistry {

    // post shaders
    public static final ResourceLocation RAGE_SHADER = Supplementaries.res("shaders/post/rage.json");
    public static final ResourceLocation BARBARIC_RAGE_SHADER = Supplementaries.res("shaders/post/barbaric_rage.json");
    public static final ResourceLocation FLARE_SHADER = Supplementaries.res("shaders/post/flare.json");
    public static final ResourceLocation GLITTER_SHADER = Supplementaries.res("shaders/post/glitter.json");
    public static final ResourceLocation BLACK_AND_WHITE_SHADER = Supplementaries.res("shaders/post/black_and_white.json");
    public static final ResourceLocation DESATURATE_SHADER = Supplementaries.res("shaders/post/desaturate.json");
    // core shaders
    public static final CoreShaderContainer ENTITY_OFFSET_SHADER = new CoreShaderContainer(GameRenderer::getRendertypeEntityCutoutShader);
    public static final CoreShaderContainer NOISE_SHADER = new CoreShaderContainer(GameRenderer::getRendertypeEntitySolidShader);
    public static final CoreShaderContainer SPHERE_SHADER = new CoreShaderContainer(GameRenderer::getRendertypeEntitySolidShader);
    //entity models
    public static final ModelLayerLocation BELLOWS_MODEL = loc("bellows");
    public static final ModelLayerLocation CLOCK_HANDS_MODEL = loc("clock_hands");
    public static final ModelLayerLocation GLOBE_BASE_MODEL = loc("globe");
    public static final ModelLayerLocation GLOBE_SPECIAL_MODEL = loc("globe_special");
    public static final ModelLayerLocation RED_MERCHANT_MODEL = loc("red_merchant");
    public static final ModelLayerLocation PLUNDERER_MODEL = loc("plunderer");
    public static final ModelLayerLocation HAT_STAND_MODEL = loc("hat_stand");
    public static final ModelLayerLocation CANNONBALL_MODEL = loc("cannonball");
    public static final ModelLayerLocation HAT_STAND_MODEL_ARMOR = loc("hat_stand_armor");
    public static final ModelLayerLocation JARVIS_MODEL = loc("jarvis");
    public static final ModelLayerLocation JAR_MODEL = loc("jar");
    public static final ModelLayerLocation PICKLE_MODEL = loc("pickle");
    public static final ModelLayerLocation ENDERMAN_HEAD_MODEL = loc("enderman_head");
    public static final ModelLayerLocation SPIDER_HEAD_MODEL = loc("spider_head");
    public static final ModelLayerLocation PARTY_CREEPER_MODEL = loc("party_creeper");
    public static final ModelLayerLocation CANNON_MODEL = loc("cannon");
    public static final ModelLayerLocation WIND_VANE_MODEL = loc("wind_vane");
    public static final ModelLayerLocation BUNTING_MODEL = loc("bunting");
    public static final ModelLayerLocation PIGNATA_MODEL = loc("pignata");
    public static final ModelLayerLocation ROPE_LEASH_KNOT_MODEL = loc("rope_leash_knot");
    public static final ModelLayerLocation SMALL_ROPE_LEASH_KNOT_MODEL = loc("rope_leash_knot_small");

    //special models locations
    public static final ModelResourceLocation FLUTE_3D_MODEL = modelRes("item/flute_in_hand");
    public static final ModelResourceLocation FLUTE_2D_MODEL = modelRes("item/flute_gui");
    public static final ModelResourceLocation POPPER_HEAD_MODEL = modelRes("item/confetti_popper_head");
    public static final ModelResourceLocation POPPER_GUI_MODEL = modelRes("item/confetti_popper_in_hand");
    public static final ModelResourceLocation QUIVER_3D_MODEL = modelRes("item/quiver_in_hand_dyed");
    public static final ModelResourceLocation QUIVER_2D_MODEL = modelRes("item/quiver_gui_dyed");
    public static final ModelResourceLocation ALTIMETER_TEMPLATE = modelRes("item/altimeter_template");
    public static final ModelResourceLocation ALTIMETER_OVERLAY = modelRes("item/altimeter_overlay");
    public static final ModelResourceLocation LUNCH_BOX_ITEM_MODEL = modelRes("item/lunch_basket_gui");
    public static final ModelResourceLocation LUNCH_BOX_DYED_ITEM_MODEL = modelRes("item/lunch_basket_gui_dyed");
    public static final ModelResourceLocation LUNCH_BOX_OPEN_ITEM_MODEL = modelRes("item/lunch_basket_gui_open");
    public static final ModelResourceLocation LUNCH_BOX_OPEN_DYED_ITEM_MODEL = modelRes("item/lunch_basket_gui_open_dyed");

    public static final ModelResourceLocation BOAT_MODEL = modelRes("block/jar_boat_ship");
    public static final ModelResourceLocation BLACKBOARD_FRAME = modelRes("block/blackboard_frame");
    public static final Supplier<Map<WoodType, ModelResourceLocation>> WAY_SIGN_MODELS = Suppliers.memoize(() ->
            WoodTypeRegistry.INSTANCE.getValues().stream().collect(Collectors.toMap(Function.identity(),
                    w -> modelRes("block/way_signs/" + w.getVariantId("way_sign"))))
    );

    @SuppressWarnings("all")
    public static final KeyMapping QUIVER_KEYBIND = new KeyMapping("supplementaries.keybind.quiver",
            InputConstants.Type.KEYSYM,
            InputConstants.getKey("key.keyboard.v").getValue(),
            "supplementaries.gui.controls");

    private static ModelLayerLocation loc(String name) {
        return new ModelLayerLocation(Supplementaries.res(name), name);
    }

    private static ModelResourceLocation modelRes(String name) {
        var id = Supplementaries.res("special_models/" + name);
        return RenderUtil.getStandaloneModelLocation(id);
    }

    public static void init() {
        CompatHandlerClient.init();
        ClientHelper.addClientSetup(ClientRegistry::setup);
        // a spinnable globe instead of the mod icon on the config screen
        ConfigScreenExtensions.registerShowcase(Supplementaries.MOD_ID, GlobeShowcaseWidget.SHOWCASE);
        ClientHelper.addClientReloadListener(() -> MobHeadShadersManager.INSTANCE, Supplementaries.res("mob_head_effects"));
        ClientHelper.addClientReloadListener(() -> PlaceableBookManagerClient.INSTANCE, Supplementaries.res("placeable_books_visuals"));
        ClientHelper.addClientReloadListener(() -> FlowerBoxModelsManager.INSTANCE, Supplementaries.res("flower_box_plants"));


        ClientHelper.addEntityRenderersRegistration(ClientRegistry::registerEntityRenderers);
        ClientHelper.addEntityLayersRegistration(ClientRegistry::registerEntityLayers);
        ClientHelper.addBlockEntityRenderersRegistration(ClientRegistry::registerBlockEntityRenderers);
        ClientHelper.addBlockColorsRegistration(ClientRegistry::registerBlockColors);
        ClientHelper.addItemColorsRegistration(ClientRegistry::registerItemColors);
        ClientHelper.addParticleRegistration(ClientRegistry::registerParticles);
        ClientHelper.addModelLayerRegistration(ClientRegistry::registerModelLayers);
        ClientHelper.addTooltipComponentRegistration(ClientRegistry::registerTooltipComponent);
        ClientHelper.addModelLoaderRegistration(ClientRegistry::registerModelLoaders);
        ClientHelper.addItemDecoratorsRegistration(ClientRegistry::registerItemDecorators);
        ClientHelper.addKeyBindRegistration(ClientRegistry::registerKeyBinds);
        ClientHelper.addShaderRegistration(ClientRegistry::registerShaders);
        ClientHelper.addItemRenderersRegistration(ClientRegistry::registerItemRenderers);
        ClientHelper.addMenuScreensRegistration(ClientRegistry::registerMenuScreens);
    }

    public static void setup() {

        //compat
        CompatHandlerClient.setup(); //if this fails other stuff below will to. In other words we'll at least know that it failed since nothing will work anymore

        //map markers
        ModMapMarkersClient.init();

        if (CommonConfigs.Tools.ANTIQUE_INK_ENABLED.get()) {
            CartographyTableHelper.addSlotIcon(CartographyTableMenu.ADDITIONAL_SLOT, ModTextures.ANTIQUE_INK_ICON);
        }

        RenderType cutoutMipped = RenderType.cutoutMipped();
        ClientHelper.registerRenderType(ModRegistry.COG_BLOCK.get(), cutoutMipped);
        ModRegistry.AWNINGS.values().forEach(c -> ClientHelper.registerRenderType(c.get(), cutoutMipped));
        ClientHelper.registerRenderType(ModRegistry.CRYSTAL_DISPLAY.get(), cutoutMipped);

        RenderType cutout = RenderType.cutout();
        ClientHelper.registerRenderType(ModRegistry.WIND_VANE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.CONFETTI_LITTER.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.FIRE_PIT.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BUNTING_ROPE_BLOCK.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BOOK_PILE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BOOK_PILE_H.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GLOBE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GLOBE_SEPIA.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.CRANK.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.WAY_SIGN.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.REDSTONE_LANTERN.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BELLOWS.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE_WALL.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE_WALL_SOUL.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE_SOUL.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE_WALL_GREEN.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE_GREEN.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.ITEM_SHELF.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.CAGE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.SCONCE_LEVER.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.HOURGLASS.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BLACKBOARD.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GOLD_DOOR.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GOLD_TRAPDOOR.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BAMBOO_SPIKES.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.NETHERITE_DOOR.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.NETHERITE_TRAPDOOR.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.ROPE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.FLAX.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.FLAX_WILD.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.FLAX_POT.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.BARNACLES.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.JAR_BOAT.get(), RenderType.translucent());
        ClientHelper.registerRenderType(ModRegistry.GOBLET.get(), RenderType.translucent(), cutout);
        ClientHelper.registerRenderType(ModRegistry.FAUCET.get(), RenderType.translucent(), cutout);
        ClientHelper.registerRenderType(ModRegistry.JAR.get(), RenderType.translucent(), cutout);
        ClientHelper.registerRenderType(ModRegistry.FLOWER_BOX.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.TIMBER_FRAME.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.TIMBER_BRACE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.TIMBER_CROSS_BRACE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.IRON_GATE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GOLD_GATE.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GOLD_BARS.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.GUNPOWDER_BLOCK.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.CANNON.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.ROPE_KNOT.get(), cutout);
        ClientHelper.registerRenderType(ModRegistry.LUNCH_BASKET.get(), cutout);
        ModRegistry.CANDLE_HOLDERS.values().forEach(c -> ClientHelper.registerRenderType(c.get(), cutout));
        ModRegistry.BUNTING_BLOCKS.values().forEach(c -> ClientHelper.registerRenderType(c.get(), cutout));
        ModRegistry.BUNTING_WALL_BLOCKS.values().forEach(c -> ClientHelper.registerRenderType(c.get(), cutout));

        ClientHelper.registerRenderType(ModFluids.LUMISENE_BLOCK.get(), cutoutMipped);
        ClientHelper.registerFluidRenderType(ModFluids.LUMISENE_FLUID.get(), RenderType.translucent());

        ItemProperties.register(Items.CROSSBOW, Supplementaries.res("rope_arrow"),
                new CrossbowProperty(ModRegistry.ROPE_ARROW_ITEM.get()));

        ClampedItemPropertyFunction antiqueProp = (itemStack, clientLevel, livingEntity, i) -> AntiqueInkItem.hasAntiqueInk(itemStack) ? 1 : 0;
        ItemProperties.register(Items.WRITTEN_BOOK, Supplementaries.res("antique_ink"), antiqueProp);
        ItemProperties.register(Items.FILLED_MAP, Supplementaries.res("antique_ink"), antiqueProp);

        ItemProperties.register(ModRegistry.SLINGSHOT_ITEM.get(), Supplementaries.res("pull"),
                (stack, world, entity, s) -> {
                    if (entity == null || entity.getUseItem() != stack) {
                        return 0.0F;
                    } else {
                        return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / SlingshotItem.getChargeDuration(stack, entity);
                    }
                });


        ItemProperties.register(ModRegistry.SLINGSHOT_ITEM.get(), Supplementaries.res("pulling"),
                (stack, world, entity, s) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);


        ItemProperties.register(ModRegistry.BUBBLE_BLOWER.get(), Supplementaries.res("using"),
                (stack, world, entity, s) -> entity != null && entity.isUsingItem() && ItemStack.isSameItemSameComponents(stack, entity.getUseItem()) ? 1.0F : 0.0F);


        ModRegistry.PRESENTS.values().forEach(i -> ItemProperties.register(i.get().asItem(), Supplementaries.res("packed"),
                (stack, world, entity, s) -> 1));

        ModRegistry.TRAPPED_PRESENTS.values().forEach(i -> ItemProperties.register(i.get().asItem(), Supplementaries.res("primed"),
                (stack, world, entity, s) -> TrappedPresentBlockTile.isPrimed(stack) ? 1.0F : 0F));

        ItemProperties.register(ModRegistry.CANDY_ITEM.get(), Supplementaries.res("wrapping"),
                (stack, world, entity, s) -> MiscUtils.getFestivity().getCandyWrappingIndex());

        ItemProperties.register(ModRegistry.QUIVER_ITEM.get(), Supplementaries.res("dyed"),
                (stack, world, entity, s) -> stack.has(DataComponents.DYED_COLOR) ? 1 : 0);

        ItemProperties.register(ModRegistry.LUNCH_BASKET_ITEM.get(), Supplementaries.res("dyed"),
                (stack, world, entity, s) -> stack.has(DataComponents.DYED_COLOR) ? 1 : 0);

        ItemProperties.register(ModRegistry.GLOBE_ITEM.get(), Supplementaries.res("type"),
                new GlobeProperty());

        //ItemModelsProperties.register(ModRegistry.SPEEDOMETER_ITEM.get(), new ResourceLocation("speed"),
        //       new SpeedometerItem.SpeedometerItemProperty());
    }

    private static void registerMenuScreens(ClientHelper.MenuScreenEvent event) {

        event.register(ModMenuTypes.PULLEY_BLOCK.get(), PulleyScreen::new);
        event.register(ModMenuTypes.LUNCH_BASKET.get(), new MenuScreens.ScreenConstructor<VariableSizeContainerMenu, VariableSizeContainerScreen>() {
            @Override
            public VariableSizeContainerScreen create(VariableSizeContainerMenu menu, Inventory inventory, Component title) {
                return new VariableSizeContainerScreen(menu, inventory, title, ModTextures.LUNCH_BASKET_GUI_TEXTURE);
            }
        });
        event.register(ModMenuTypes.SACK.get(), new MenuScreens.ScreenConstructor<VariableSizeContainerMenu, VariableSizeContainerScreen>() {
            @Override
            public VariableSizeContainerScreen create(VariableSizeContainerMenu menu, Inventory inventory, Component title) {
                return new VariableSizeContainerScreen(menu, inventory, title, ModTextures.SACK_GUI_TEXTURE);
            }
        });
        event.register(ModMenuTypes.SAFE.get(), ShulkerBoxScreen::new);
        event.register(ModMenuTypes.PRESENT_BLOCK.get(), PresentScreen::new);
        event.register(ModMenuTypes.TRAPPED_PRESENT_BLOCK.get(), TrappedPresentScreen::new);
        event.register(ModMenuTypes.NOTICE_BOARD.get(), NoticeBoardScreen::new);
        event.register(ModMenuTypes.CANNON.get(), CannonScreen::new);
        event.register(ModMenuTypes.RED_MERCHANT.get(), RedMerchantScreen::new);
    }

    @EventCalled
    private static void registerKeyBinds(ClientHelper.KeyBindEvent event) {
        event.register(QUIVER_KEYBIND);
    }

    @EventCalled
    private static void registerParticles(ClientHelper.ParticleEvent event) {
        event.register(ModParticles.SPEAKER_SOUND.get(), SpeakerSoundParticle.Factory::new);
        event.register(ModParticles.GREEN_FLAME.get(), FlameParticle.Provider::new);
        event.register(ModParticles.DRIPPING_LIQUID.get(), DrippingLiquidParticle.Factory::new);
        event.register(ModParticles.FALLING_LIQUID.get(), FallingLiquidParticle.Factory::new);
        event.register(ModParticles.SPLASHING_LIQUID.get(), ColoredSplashingParticle::new);
        event.register(ModParticles.BOMB_EXPLOSION_PARTICLE.get(), BombExplosionParticle.Factory::new);
        event.register(ModParticles.BOMB_EXPLOSION_PARTICLE_EMITTER.get(), BombExplosionEmitterParticle.Factory::new);
        event.register(ModParticles.BOMB_SMOKE_PARTICLE.get(), BombSmokeParticle.Factory::new);
        event.register(ModParticles.BOTTLING_XP_PARTICLE.get(), BottlingXpParticle.Factory::new);
        event.register(ModParticles.SPARKLE_PARTICLE.get(), SparkleParticle.Factory::new);
        event.register(ModParticles.EMBER_SPARK_PARTICLE.get(), EmberSparkParticle.Factory::new);
        event.register(ModParticles.FEATHER_PARTICLE.get(), FeatherParticle.Factory::new);
        event.register(ModParticles.SLINGSHOT_PARTICLE.get(), SlingshotParticle.Factory::new);
        event.register(ModParticles.STASIS_PARTICLE.get(), StasisParticle.Factory::new);
        event.register(ModParticles.CONFETTI_PARTICLE.get(), ConfettiParticle.Factory::new);
        event.register(ModParticles.CONFETTI_PARTICLE_DYED.get(), ConfettiParticle.DyeFactory::new);
        event.register(ModParticles.STREAMER_PARTICLE.get(), StreamerParticle.Factory::new);
        event.register(ModParticles.STREAMER_PARTICLE_DYED.get(), StreamerParticle.DyeFactory::new);
        event.register(ModParticles.WIND_STREAM.get(), WindTrailParticle.Factory::new);
        event.register(ModParticles.WIND_SWIRL.get(), WindSwirlParticle.Factory::new);
        event.register(ModParticles.ROTATION_TRAIL.get(), RotationTrailParticle.Factory::new);
        event.register(ModParticles.ROTATION_TRAIL_EMITTER.get(), RotationTrailEmitter.Factory::new);
        event.register(ModParticles.SUDS_PARTICLE.get(), SudsParticle.Factory::new);
        event.register(ModParticles.SUDS_PARTICLE_EMITTER.get(), SudsEmitterParticle.Factory::new);
        event.register(ModParticles.ASH_PARTICLE.get(), AshParticleFactory::new);
        event.register(ModParticles.BUBBLE_BLOCK_PARTICLE.get(), BubbleBlockParticle.Factory::new);
        event.register(ModParticles.SUGAR_PARTICLE.get(), SugarParticle.Factory::new);
        event.register(ModParticles.CANNON_FIRE_PARTICLE.get(), CannonFireParticle.Factory::new);
        event.register(ModParticles.BOMB_CHARGE.get(), BombChargeParticle.Factory::new);
    }

    @EventCalled
    private static void registerEntityRenderers(ClientHelper.EntityRendererEvent event) {
        //entities
        event.register(ModEntities.CANNON_BOAT.get(), CannonBoatRenderer::new);
        event.register(ModEntities.BOMB.get(), BombRenderer::new);
        event.register(ModEntities.THROWABLE_BRICK.get(), context -> new ImprovedThrownItemRenderer<>(context, 1));
        if (!CompatHandler.AMENDMENTS || !AmendmentsCompat.has3DSlimeballRenderer()) {
            event.register(ModEntities.THROWABLE_SLIMEBALL.get(), context -> new ImprovedThrownItemRenderer<>(context, 1));
        }
        if (ClientConfigs.Items.CANNONBALL_3D.get()) {
            event.register(ModEntities.CANNONBALL.get(), context -> new CannonballRenderer<>(context, 1.615f));
        } else {
            event.register(ModEntities.CANNONBALL.get(), context -> new ImprovedThrownItemRenderer<>(context, 1.615f));
        }
        event.register(ModEntities.PLUNDERER.get(), PlundererRenderer::new);
        event.register(ModEntities.SLINGSHOT_PROJECTILE.get(), SlingshotProjectileRenderer::new);
        event.register(ModEntities.DISPENSER_MINECART.get(), c -> new MinecartRenderer<>(c, ModelLayers.HOPPER_MINECART));
        event.register(ModEntities.RED_MERCHANT.get(), RedMerchantRenderer::new);
        event.register(ModEntities.HAT_STAND.get(), HatStandRenderer::new);
        event.register(ModEntities.PIGNATA.get(), PignataRenderer::new);
        event.register(ModEntities.ROPE_ARROW.get(), RopeArrowRenderer::new);
        event.register(ModEntities.FALLING_URN.get(), FallingBlockRenderer::new);
        event.register(ModEntities.FALLING_ASH.get(), FallingBlockRendererGeneric::new);
        event.register(ModEntities.FALLING_SACK.get(), FallingBlockRenderer::new);
        event.register(ModEntities.PEARL_MARKER.get(), NoopRenderer::new);
    }

    @EventCalled
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerEntityLayers(EntityType<? extends LivingEntity> type, LivingEntityRenderer<?, ?> renderer,
                                             ClientHelper.EntityLayerEvent.LayerAdder adder,
                                             EntityRendererProvider.Context context) {
        var models = context.getModelSet();
        if (type == EntityType.PLAYER) {
            adder.add(new QuiverLayer(renderer, false));
            adder.add(new JarredHeadLayer(renderer, models));
            adder.add(new PartyHatLayer.Generic(renderer, models));
        } else if (type == EntityType.SKELETON || type == EntityType.STRAY) {
            adder.add(new QuiverLayer(renderer, true));
        } else if (type == EntityType.CREEPER) {
            adder.add(new PartyHatLayer.Creeper(renderer, models, context.getItemInHandRenderer()));
        }
        //dragon has no head to slime
        if (type != EntityType.ENDER_DRAGON) {
            adder.add(new SlimedLayer<>(renderer));
        }
    }

    @EventCalled
    private static void registerBlockEntityRenderers(ClientHelper.BlockEntityRendererEvent event) {
        event.register(ModRegistry.DOORMAT_TILE.get(), DoormatBlockTileRenderer::new);
        event.register(ModRegistry.CLOCK_BLOCK_TILE.get(), ClockBlockTileRenderer::new);
        event.register(ModRegistry.PEDESTAL_TILE.get(), PedestalBlockTileRenderer::new);
        event.register(ModRegistry.WIND_VANE_TILE.get(), WindVaneBlockTileRenderer::new);
        event.register(ModRegistry.NOTICE_BOARD_TILE.get(), NoticeBoardBlockTileRenderer::new);
        event.register(ModRegistry.JAR_TILE.get(), JarBlockTileRenderer::new);
        event.register(ModRegistry.SPRING_LAUNCHER_ARM_TILE.get(), SpringLauncherArmBlockTileRenderer::new);
        event.register(ModRegistry.WAY_SIGN_TILE.get(), SignPostBlockTileRenderer::new);
        event.register(ModRegistry.BELLOWS_TILE.get(), BellowsBlockTileRenderer::new);
        event.register(ModRegistry.FLAG_TILE.get(), FlagBlockTileRenderer::new);
        event.register(ModRegistry.ITEM_SHELF_TILE.get(), ItemShelfBlockTileRenderer::new);
        event.register(ModRegistry.CAGE_TILE.get(), CageBlockTileRenderer::new);
        event.register(ModRegistry.GLOBE_TILE.get(), GlobeBlockTileRenderer::new);
        event.register(ModRegistry.HOURGLASS_TILE.get(), HourGlassBlockTileRenderer::new);
        event.register(ModRegistry.BLACKBOARD_TILE.get(), BlackboardBlockTileRenderer::new);
        event.register(ModRegistry.STATUE_TILE.get(), StatueBlockTileRenderer::new);
        event.register(ModRegistry.BOOK_PILE_TILE.get(), BookPileBlockTileRenderer::new);
        event.register(ModRegistry.JAR_BOAT_TILE.get(), JarBoatTileRenderer::new);
        event.register(ModRegistry.BUBBLE_BLOCK_TILE.get(), BubbleBlockTileRenderer::new);
        event.register(ModRegistry.ENDERMAN_SKULL_TILE.get(), EndermanSkullBlockTileRenderer::new);
        event.register(ModRegistry.SPIDER_SKULL_TILE.get(), SkullBlockRenderer::new);
        event.register(ModRegistry.CANNON_TILE.get(), CannonBlockTileRenderer::new);
        event.register(ModRegistry.BUNTING_TILE.get(), BuntingBlockTileRenderer::new);
        event.register(ModRegistry.MOVING_SLIDY_BLOCK_TILE.get(), SlidyBlockRenderer::new);
        event.register(ModRegistry.MOVING_PULLEY_BLOCK_TILE.get(), MovingPulleyRenderer::new);
    }

    @EventCalled
    private static void registerShaders(ClientHelper.ShaderEvent event) {
        event.register(Supplementaries.res("static_noise"), DefaultVertexFormat.NEW_ENTITY, NOISE_SHADER::assign);
        event.register(Supplementaries.res("spherify"), DefaultVertexFormat.NEW_ENTITY, SPHERE_SHADER::assign);
        event.register(Supplementaries.res("entity_cutout_texture_offset"), DefaultVertexFormat.NEW_ENTITY, ENTITY_OFFSET_SHADER::assign);
    }

    @EventCalled
    private static void registerItemRenderers(ClientHelper.ItemRendererEvent event) {
        event.register(ModRegistry.ALTIMETER_ITEM.get(), new AltimeterItemRenderer());
        event.register(ModRegistry.CAGE_ITEM.get(), new CageItemRenderer());
        event.register(ModRegistry.JAR_ITEM.get(), new JarItemRenderer());
        event.register(ModRegistry.BLACKBOARD_ITEM.get(), new BlackboardItemRenderer());
        event.register(ModRegistry.BUBBLE_BLOCK_ITEM.get(), new BubbleBlockItemRenderer());
        event.register(ModRegistry.LUNCH_BASKET_ITEM.get(), new LunchBoxItemRenderer());
        var renderer = new FlagItemRenderer();
        for (var f : ModRegistry.FLAGS.values()) {
            event.register(f.get(), renderer);
        }
    }

    @EventCalled
    private static void registerModelLoaders(ClientHelper.ModelLoaderEvent event) {
        event.register(Supplementaries.res("frame_block"), new NestedModelLoader("overlay", FrameBlockBakedModel::new));
        event.register(Supplementaries.res("flower_box"), new NestedModelLoader("box", FlowerBoxBakedModel::new));
        event.register(Supplementaries.res("rope_knot"), new NestedModelLoader("knot", RopeKnotBlockBakedModel::new));
        event.register(Supplementaries.res("blackboard"), new NestedModelLoader("frame", BlackboardBakedModel::new));
        event.register(Supplementaries.res("random_rotation"), new NestedModelLoader("model", RandomRotationModel::new));
        event.register(Supplementaries.res("way_sign"), SignPostBlockBakedModel::new);
        event.register(Supplementaries.res("goblet"), new GobletModelLoader());
        event.register(Supplementaries.res("extra_rotation"), new AwningModelLoader());
        event.register(Supplementaries.res("faucet"), new FaucetModelLoader());
        event.register(Supplementaries.res("book_pile"), BookPileModel::new);
        event.register(Supplementaries.res("rope_bunting"), RopeBuntingsBakedModel::new);
        event.register(Supplementaries.res("jar"), new JarModelLoader());
    }

    @EventCalled
    private static void registerItemDecorators(ClientHelper.ItemDecoratorEvent event) {
        if (ClientConfigs.Items.QUIVER_OVERLAY.get()) {
            event.register(ModRegistry.QUIVER_ITEM.get(), new SelectableItemOverlayRenderer());
        }
        if (ClientConfigs.Items.LUNCH_BOX_OVERLAY.get()) {
            event.register(ModRegistry.LUNCH_BASKET_ITEM.get(), new SelectableItemOverlayRenderer());
        }
        if (ClientConfigs.Tweaks.PROJECTILE_WEAPON_OVERLAY.get()) {
            event.register(ModRegistry.SLINGSHOT_ITEM.get(), new SlingshotItemOverlayRenderer());

            for (var i : BuiltInRegistries.ITEM) {
                if (i instanceof ProjectileWeaponItem && i != ModRegistry.SLINGSHOT_ITEM.get()) {
                    event.register(i, new ProjectileWeaponOverlayRenderer());
                }
            }
        }
    }

    @EventCalled
    private static void registerTooltipComponent(ClientHelper.TooltipComponentEvent event) {
        event.register(BlackboardData.class, BlackboardTooltipComponent::new);
        event.register(QuiverContent.class, SelectableContainerTooltip::new);
        event.register(LunchBaskedContent.class, SelectableContainerTooltip::new);
        event.register(SelectableContainerContent.class, SelectableContainerTooltip::new);
        event.register(BannerPatternTooltip.class, BannerPatternTooltipComponent::new);
        event.register(PaintingTooltip.class, PaintingTooltipComponent::new);
        event.register(SherdTooltip.class, SherdTooltipComponent::new);
    }

    @EventCalled
    private static void registerBlockColors(ClientHelper.BlockColorEvent event) {
        event.register(new TippedSpikesColor(), ModRegistry.BAMBOO_SPIKES.get());
        event.register(new DefaultWaterColor(), ModRegistry.JAR_BOAT.get());
        event.register(new MimicBlockColor(), ModRegistry.WAY_SIGN.get(), ModRegistry.TIMBER_BRACE.get(),
                ModRegistry.TIMBER_FRAME.get(), ModRegistry.TIMBER_CROSS_BRACE.get(),
                ModRegistry.ROPE_KNOT.get());
        event.register(new CogBlockColor(), ModRegistry.COG_BLOCK.get());
        event.register(new GunpowderBlockColor(), ModRegistry.GUNPOWDER_BLOCK.get());
        event.register(new FlowerBoxColor(), ModRegistry.FLOWER_BOX.get());
        event.register(new FluidColor(false), ModRegistry.GOBLET.get(), ModRegistry.JAR.get());
        event.register(new LunchBasketColor(), ModRegistry.LUNCH_BASKET.get());
    }

    @EventCalled
    private static void registerItemColors(ClientHelper.ItemColorEvent event) {
        event.register(new TippedSpikesColor(), ModRegistry.BAMBOO_SPIKES_TIPPED_ITEM.get());
        event.register(new DefaultWaterColor(), ModRegistry.JAR_BOAT.get());
        event.register((itemStack, i) -> i == 0 ? -1 :
                        DyedItemColor.getOrDefault(itemStack, -6265536),
                ModRegistry.QUIVER_ITEM.get());
        event.register((itemStack, i) -> i == 0 ? -1 :
                        DyedItemColor.getOrDefault(itemStack, DyeColor.RED.getMapColor().col),
                ModRegistry.LUNCH_BASKET_ITEM.get());
    }

    @EventCalled
    private static void registerModelLayers(ClientHelper.ModelLayerEvent event) {
        event.register(BELLOWS_MODEL, BellowsBlockTileRenderer::createMesh);
        event.register(CLOCK_HANDS_MODEL, ClockBlockTileRenderer::createMesh);
        event.register(GLOBE_BASE_MODEL, GlobeBlockTileRenderer::createBaseMesh);
        event.register(GLOBE_SPECIAL_MODEL, GlobeBlockTileRenderer::createSpecialMesh);
        event.register(RED_MERCHANT_MODEL, RedMerchantRenderer::createMesh);
        event.register(PLUNDERER_MODEL, PlundererModel::createMesh);
        event.register(HAT_STAND_MODEL, HatStandModel::createMesh);
        event.register(CANNONBALL_MODEL, CannonballRenderer::createMesh);
        event.register(HAT_STAND_MODEL_ARMOR, HatStandModel::createArmorMesh);
        event.register(JARVIS_MODEL, JarredModel::createMesh);
        event.register(JAR_MODEL, JarredHeadLayer::createMesh);
        event.register(PICKLE_MODEL, PickleModel::createMesh);
        event.register(ENDERMAN_HEAD_MODEL, EndermanSkullModel::createMesh);
        event.register(SPIDER_HEAD_MODEL, ClientRegistry::createSpiderHead);
        event.register(PARTY_CREEPER_MODEL, PartyHatLayer::createMesh);
        event.register(CANNON_MODEL, CannonBlockTileRenderer::createMesh);
        event.register(WIND_VANE_MODEL, WindVaneBlockTileRenderer::createMesh);
        event.register(BUNTING_MODEL, BuntingBlockTileRenderer::createMesh);
        event.register(PIGNATA_MODEL, PignataRenderer::createMesh);
        event.register(ROPE_LEASH_KNOT_MODEL, ClientRegistry::createRopeLeashKnot);
        event.register(SMALL_ROPE_LEASH_KNOT_MODEL, ClientRegistry::createSmallRopeLeashKnot);
    }

    private static LayerDefinition createRopeLeashKnot() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("knot", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-3.0F, -8.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    private static LayerDefinition createSmallRopeLeashKnot() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("knot", CubeListBuilder.create()
                .texOffs(2, 2)
                .addBox(-2, -8, -2, 4, 4, 4, new CubeDeformation(0.01f)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    //same as spider head. We do this because texture pack like to decapitate the spider model. Looking at you, Fresh
    private static LayerDefinition createSpiderHead() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartPose partPose = PartPose.offset(0.0F, -0.0F, 0.0F);
        partDefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 4)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), partPose);
        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    public static LevelLightEngine getLightEngine() {
        return Minecraft.getInstance().level.getLightEngine();
    }

    private static class GlobeProperty implements ClampedItemPropertyFunction {

        @Override
        public float call(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
            var customName = itemStack.get(DataComponents.CUSTOM_NAME);
            if (customName != null) {
                return GlobeManager.getNamedGlobeTextureID(customName.getString());
            }
            return Float.NEGATIVE_INFINITY;
        }

        @Override
        public float unclampedCall(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity
                livingEntity, int i) {
            return call(itemStack, clientLevel, livingEntity, i);
        }

    }

    private record CrossbowProperty(Item projectile) implements ClampedItemPropertyFunction {

        @Override
        public float call(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
            ChargedProjectiles chargedProjectiles = stack.get(DataComponents.CHARGED_PROJECTILES);
            return chargedProjectiles != null && chargedProjectiles.contains(projectile) ? 1.0F : 0.0F;
        }

        @Override
        public float unclampedCall(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
            return 0;
        }
    }

    public static class ColoredSplashingParticle extends SplashParticle.Provider {
        public ColoredSplashingParticle(SpriteSet sprites) {
            super(sprites);
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double r, double g, double b) {
            var p = super.createParticle(type, level, x, y, z, 0, 0, 0);
            p.setColor((float) r, (float) g, (float) b);
            return p;
        }
    }


    private static class AshParticleFactory implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public AshParticleFactory(SpriteSet pSprites) {
            this.sprites = pSprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed) {
            Particle p = new SnowflakeParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, sprites) {
                @Override
                public void tick() {
                    Vec3 wind = WindHelper.getParticleWind(level, x, y, z, 0.004);
                    this.xd += wind.x;
                    this.zd += wind.z;
                    super.tick();
                }
            };
            float yellow = pLevel.random.nextFloat() * 0.05f;
            p.setColor(108 / 255f
                    + yellow, 103 / 255F + yellow, 103 / 255f);
            return p;
        }
    }
}
