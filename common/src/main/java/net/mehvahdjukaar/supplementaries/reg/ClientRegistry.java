package net.mehvahdjukaar.supplementaries.reg;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.moonlight.api.item.ClientAnimationExtension;
import net.mehvahdjukaar.moonlight.api.client.ExtraEntityRenderDataKey;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigScreenExtensions;
import net.mehvahdjukaar.moonlight.api.client.model.CustomUnbakedModel;
import net.mehvahdjukaar.moonlight.api.client.model.NestedUnbakedModel;
import net.mehvahdjukaar.moonlight.api.client.renderer.FallingBlockRendererGeneric;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.util.CartographyTableHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonRiderRenderer;
import net.mehvahdjukaar.supplementaries.client.FlowerBoxModelsManager;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.LumiseneFluidRenderProperties;
import net.mehvahdjukaar.supplementaries.client.MobHeadShadersManager;
import net.mehvahdjukaar.supplementaries.client.ModRenderTypes;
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
import net.mehvahdjukaar.supplementaries.common.network.ClientReceivers;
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
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.RandomSource;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PicklePlayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ClientRegistry {

    public static final ExtraEntityRenderDataKey<Boolean> THICK_GOLEM = ExtraEntityRenderDataKey.create(Supplementaries.res("thick_golem"));
    public static final ExtraEntityRenderDataKey<Boolean> PARTYING_SHOULDER_PARROTS = ExtraEntityRenderDataKey.create(Supplementaries.res("partying_shoulder_parrots"));

    // post shaders
    public static final Identifier RAGE_SHADER = Supplementaries.res("rage");
    public static final Identifier BARBARIC_RAGE_SHADER = Supplementaries.res("barbaric_rage");
    public static final Identifier FLARE_SHADER = Supplementaries.res("flare");
    public static final Identifier GLITTER_SHADER = Supplementaries.res("glitter");
    public static final Identifier BLACK_AND_WHITE_SHADER = Supplementaries.res("black_and_white");
    public static final Identifier DESATURATE_SHADER = Supplementaries.res("desaturate");
    // core shaders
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
    public static final ModelLayerLocation ROPE_LEASH_KNOT_MODEL = loc("rope_leash_knot");
    public static final ModelLayerLocation SMALL_ROPE_LEASH_KNOT_MODEL = loc("rope_leash_knot_small");
    public static final ModelLayerLocation PIGNATA_MODEL = loc("pignata");

    //special models locations
    public static final Identifier BOAT_MODEL = modelRes("block/jar_boat_ship");
    public static final Identifier BLACKBOARD_FRAME = modelRes("block/blackboard_frame");
    public static final Supplier<Map<WoodType, Identifier>> WAY_SIGN_MODELS = Suppliers.memoize(() ->
            WoodTypeRegistry.INSTANCE.getValues().stream().collect(Collectors.toMap(Function.identity(),
                    w -> modelRes("block/way_signs/" + w.getVariantId("way_sign"))))
    );

    @SuppressWarnings("all")
    public static final KeyMapping QUIVER_KEYBIND = new KeyMapping("supplementaries.keybind.quiver",
            InputConstants.Type.KEYSYM,
            InputConstants.getKey("key.keyboard.v").getValue(),
            KeyMapping.Category.register(Supplementaries.res("controls")));

    private static ModelLayerLocation loc(String name) {
        return new ModelLayerLocation(Supplementaries.res(name), name);
    }

    private static Identifier modelRes(String name) {
        return Supplementaries.res("special_models/" + name);
    }

    public static void init() {
        CompatHandlerClient.init();
        ClientHelper.addClientSetup(ClientRegistry::setup);
        // a spinnable globe instead of the mod icon on the config screen
        ConfigScreenExtensions.registerShowcase(Supplementaries.MOD_ID, GlobeShowcaseWidget.SHOWCASE);
        ClientHelper.addClientReloadListener(() -> MobHeadShadersManager.INSTANCE, Supplementaries.res("mob_head_effects"));
        ClientHelper.addClientReloadListener(() -> FlowerBoxModelsManager.INSTANCE, Supplementaries.res("flower_box_plants"));
        ClientHelper.addClientReloadListener(() -> PlaceableBookManagerClient.INSTANCE, Supplementaries.res("placeable_books_visuals"));


        ClientHelper.addEntityRenderersRegistration(ClientRegistry::registerEntityRenderers);
        ClientHelper.addEntityLayersRegistration(ClientRegistry::registerEntityLayers);
        ClientHelper.addEntityRenderDataRegistration(ClientRegistry::registerEntityRenderData);
        ClientHelper.addBlockEntityRenderersRegistration(ClientRegistry::registerBlockEntityRenderers);
        ClientHelper.addBlockColorsRegistration(ClientRegistry::registerBlockColors);
        ClientHelper.addItemTintSourceRegistration(ClientRegistry::registerItemTintSources);
        ClientHelper.addItemModelPropertyRegistration(ClientRegistry::registerItemModelProperties);
        ClientHelper.addItemModelRegistration(e -> e.register(Supplementaries.res("lunch_basket_selected"), LunchBoxSelectedItemRenderer.Unbaked.MAP_CODEC));
        ClientHelper.addParticleRegistration(ClientRegistry::registerParticles);
        ClientHelper.addParticleGroupRegistration(ClientRegistry::registerParticleGroups);
        ClientHelper.addModelLayerRegistration(ClientRegistry::registerModelLayers);
        ClientHelper.addTooltipComponentRegistration(ClientRegistry::registerTooltipComponent);
        ClientHelper.addBlockModelRegistration(ClientRegistry::registerBlockModels);
        ClientHelper.addItemDecoratorsRegistration(ClientRegistry::registerItemDecorators);
        ClientHelper.addKeyBindRegistration(ClientRegistry::registerKeyBinds);
        ClientHelper.addFluidModelRegistration(ClientRegistry::registerFluidModels);
        ClientHelper.addRenderPipelineRegistration(ModRenderTypes::registerPipelines);
        ClientHelper.addSpecialModelRegistration(ClientRegistry::registerSpecialModels);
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

        ClientAnimationExtension.attach(ModRegistry.FLUTE_ITEM.get(), FluteAnimation::new);
        ClientAnimationExtension.attach(ModRegistry.SLINGSHOT_ITEM.get(), SlingshotAnimation::new);
        ClientAnimationExtension.attach(ModRegistry.BUBBLE_BLOWER.get(), BubbleBlowerAnimation::new);
        for (var flag : ModRegistry.FLAGS.values()) {
            ClientAnimationExtension.attach(flag.get().asItem(), FlagAnimation::new);
        }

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
    private static void registerFluidModels(ClientHelper.FluidModelEvent event) {
        event.register(new FluidModel.Unbaked(
                new Material(LumiseneFluidRenderProperties.SINGLE_STILL_TEXTURE, true),
                new Material(LumiseneFluidRenderProperties.SINGLE_FLOWING_TEXTURE, true),
                null, null), ModFluids.LUMISENE_FLUID.get());
    }

    @EventCalled
    private static void registerParticleGroups(ClientHelper.ParticleGroupEvent event) {
        event.register(WindSwirlParticle.RENDER_TYPE, WindSwirlParticle.Group::new);
    }

    @EventCalled
    private static void registerParticles(ClientHelper.ParticleEvent event) {
        event.register(ModParticles.SPEAKER_SOUND.get(), SpeakerSoundParticle.Factory::new);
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
        event.register(ModEntities.DISPENSER_MINECART.get(), c -> new MinecartRenderer(c, ModelLayers.HOPPER_MINECART));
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
    private static void registerEntityRenderData(ClientHelper.EntityRenderDataEvent event) {
        event.register(LivingEntity.class, LivingEntityRenderState.class, SlimedLayer.SLIME_OVERLAY, SlimedLayer::extractOverlay);
        event.register(LivingEntity.class, HumanoidRenderState.class, QuiverLayer.QUIVER, QuiverLayer::extractQuiver);
        event.register(Creeper.class, CreeperRenderState.class, PartyHatLayer.Creeper.HAT, PartyHatLayer.Creeper::extractHat);
        event.register(Avatar.class, AvatarRenderState.class, PicklePlayer.RENDER_DATA, PicklePlayer::extractRenderData);
        event.register(Avatar.class, AvatarRenderState.class, PARTYING_SHOULDER_PARROTS, ClientReceivers::extractPartyingShoulderParrots);
        event.register(Avatar.class, AvatarRenderState.class, CannonRiderRenderer.IN_CANNON, CannonRiderRenderer::extractInCannon);
        event.register(Avatar.class, AvatarRenderState.class, CannonRiderRenderer.FLIGHT_VELOCITY, CannonRiderRenderer::extractFlightVelocity);
        event.register(IronGolem.class, IronGolemRenderState.class, THICK_GOLEM,
                (golem, state, partialTicks) -> golem.getUUID().getLeastSignificantBits() % 420 == 0 ? true : null);
    }

    @EventCalled
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerEntityLayers(EntityType<? extends LivingEntity> type, LivingEntityRenderer<?, ?, ?> renderer,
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
            adder.add(new PartyHatLayer.Creeper((RenderLayerParent) renderer, models));
        }
        //dragon has no head to slime
        if (type != EntityType.ENDER_DRAGON) {
            adder.add(new SlimedLayer(renderer));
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
    private static void registerSpecialModels(ClientHelper.SpecialModelEvent event) {
        event.register(Supplementaries.res("altimeter"), AltimeterItemRenderer.Unbaked.CODEC);
        event.register(Supplementaries.res("cage_content"), CageItemRenderer.Unbaked.CODEC);
        event.register(Supplementaries.res("jar_content"), JarItemRenderer.Unbaked.CODEC);
        event.register(Supplementaries.res("blackboard"), BlackboardItemRenderer.Unbaked.CODEC);
        event.register(Supplementaries.res("bubble_block"), BubbleBlockItemRenderer.Unbaked.CODEC);
        event.register(Supplementaries.res("flag"), FlagItemRenderer.Unbaked.CODEC);
    }

    @EventCalled
    private static void registerBlockModels(ClientHelper.BlockModelEvent event) {
        event.register(Supplementaries.res("frame_block"), NestedUnbakedModel.codec("overlay", FrameBlockBakedModel::new));
        event.register(Supplementaries.res("flower_box"), NestedUnbakedModel.codec("box", FlowerBoxBakedModel::new));
        event.register(Supplementaries.res("rope_knot"), NestedUnbakedModel.codec("knot", RopeKnotBlockBakedModel::new));
        event.register(Supplementaries.res("blackboard"), NestedUnbakedModel.codec("frame", BlackboardBakedModel::new));
        event.register(Supplementaries.res("random_rotation"), NestedUnbakedModel.codec("model", RandomRotationModel::new));
        event.register(Supplementaries.res("way_sign"), CustomUnbakedModel.constant(SignPostBlockBakedModel::new));
        event.register(Supplementaries.res("goblet"), GobletBakedModel.Unbaked.CODEC);
        event.register(Supplementaries.res("faucet"), FaucetBakedModel.Unbaked.CODEC);
        event.register(Supplementaries.res("book_pile"), CustomUnbakedModel.constant(BookPileModel::new));
        event.register(Supplementaries.res("rope_bunting"), CustomUnbakedModel.constant(RopeBuntingsBakedModel::new));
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
        BlockTintSource blank = BlockTintSources.constant(-1);
        event.register(List.of(new TippedSpikesColor(0), new TippedSpikesColor(1), new TippedSpikesColor(2)),
                ModRegistry.BAMBOO_SPIKES.get());
        event.register(List.of(blank, BlockTintSources.water()), ModRegistry.JAR_BOAT.get());
        event.register(List.of(new MimicBlockColor(0), new MimicBlockColor(1), new MimicBlockColor(2)),
                ModRegistry.WAY_SIGN.get(), ModRegistry.TIMBER_BRACE.get(),
                ModRegistry.TIMBER_FRAME.get(), ModRegistry.TIMBER_CROSS_BRACE.get(),
                ModRegistry.ROPE_KNOT.get());
        event.register(List.of(blank, new CogBlockColor()), ModRegistry.COG_BLOCK.get());
        event.register(List.of(new GunpowderBlockColor()), ModRegistry.GUNPOWDER_BLOCK.get());
        event.register(List.of(new FlowerBoxColor(0), new FlowerBoxColor(1), new FlowerBoxColor(2)),
                ModRegistry.FLOWER_BOX.get());
        event.register(List.of(blank, new FluidColor(false)), ModRegistry.GOBLET.get(), ModRegistry.JAR.get());
        event.register(List.of(blank, new LunchBasketColor()), ModRegistry.LUNCH_BASKET.get());
    }

    @EventCalled
    private static void registerItemTintSources(ClientHelper.ItemTintSourceEvent event) {
        event.register(Supplementaries.res("tipped_spikes"), TippedSpikesColor.CODEC); //todo: verify ingame
        event.register(Supplementaries.res("fluid"), FluidColor.CODEC);
    }

    @EventCalled
    private static void registerItemModelProperties(ClientHelper.ItemModelPropertyEvent event) {
        event.registerConditional(Supplementaries.res("rope_arrow_loaded"), RopeArrowLoaded.MAP_CODEC);
        event.registerConditional(Supplementaries.res("trapped_present_primed"), PresentPrimed.MAP_CODEC);
        event.registerConditional(Supplementaries.res("lunch_basket_open"), LunchBasketOpen.MAP_CODEC);
        event.registerRangeSelect(Supplementaries.res("slingshot_pull"), SlingshotPull.MAP_CODEC);
        //todo: verify this
        event.registerSelect(Supplementaries.res("festivity"), FestivityProperty.TYPE);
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

    private record RopeArrowLoaded() implements ConditionalItemModelProperty {
        private static final MapCodec<RopeArrowLoaded> MAP_CODEC = MapCodec.unit(new RopeArrowLoaded());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            ChargedProjectiles p = stack.get(DataComponents.CHARGED_PROJECTILES);
            return p != null && p.contains(ModRegistry.ROPE_ARROW_ITEM.get());
        }

        @Override
        public MapCodec<RopeArrowLoaded> type() {
            return MAP_CODEC;
        }
    }

    private record PresentPrimed() implements ConditionalItemModelProperty {
        private static final MapCodec<PresentPrimed> MAP_CODEC = MapCodec.unit(new PresentPrimed());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            return TrappedPresentBlockTile.isPrimed(stack);
        }

        @Override
        public MapCodec<PresentPrimed> type() {
            return MAP_CODEC;
        }
    }

    private record LunchBasketOpen() implements ConditionalItemModelProperty {

        private static final MapCodec<LunchBasketOpen> MAP_CODEC = MapCodec.unit(new LunchBasketOpen());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            var data = stack.get(ModComponents.LUNCH_BASKET_CONTENT.get());
            return data != null && data.canEatFrom();
        }

        @Override
        public MapCodec<LunchBasketOpen> type() {
            return MAP_CODEC;
        }
    }

    private record SlingshotPull() implements RangeSelectItemModelProperty {

        private static final MapCodec<SlingshotPull> MAP_CODEC = MapCodec.unit(new SlingshotPull());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            LivingEntity le = owner == null ? null : owner.asLivingEntity();
            if (le == null) return 0;

            return UseDuration.useDuration(stack, le) / (float) SlingshotItem.getChargeDuration(stack, le);
        }

        @Override
        public MapCodec<SlingshotPull> type() {
            return MAP_CODEC;
        }
    }

    private record FestivityProperty() implements SelectItemModelProperty<String> {
        private static final SelectItemModelProperty.Type<FestivityProperty, String> TYPE =
                SelectItemModelProperty.Type.create(MapCodec.unit(new FestivityProperty()), Codec.STRING);

        @Override
        public String get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            return MiscUtils.getFestivity().name().toLowerCase(Locale.ROOT);
        }

        @Override
        public SelectItemModelProperty.Type<FestivityProperty, String> type() {
            return TYPE;
        }

        @Override
        public Codec<String> valueCodec() {
            return Codec.STRING;
        }
    }

    public static class ColoredSplashingParticle extends SplashParticle.Provider {
        public ColoredSplashingParticle(SpriteSet sprites) {
            super(sprites);
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double r, double g, double b, RandomSource random) {
            var p = super.createParticle(type, level, x, y, z, 0, 0, 0, random);
            ((SingleQuadParticle) p).setColor((float) r, (float) g, (float) b);
            return p;
        }
    }


    private static class AshParticleFactory implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public AshParticleFactory(SpriteSet pSprites) {
            this.sprites = pSprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            SingleQuadParticle p = new SnowflakeParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, sprites) {
                @Override
                public void tick() {
                    Vec3 wind = WindHelper.getParticleWind(level, x, y, z, 0.004);
                    this.xd += wind.x;
                    this.zd += wind.z;
                    super.tick();
                }
            };
            float yellow = pLevel.getRandom().nextFloat() * 0.05f;
            p.setColor(108 / 255f
                    + yellow, 103 / 255F + yellow, 103 / 255f);
            return p;
        }
    }
}
