package net.mehvahdjukaar.supplementaries.platform;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonChargeHud;
import net.mehvahdjukaar.supplementaries.client.hud.SlimedOverlayHud;
import net.mehvahdjukaar.supplementaries.client.hud.platform.SelectableContainerItemHudImpl;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.EndermanSkullModel;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.SkullWithEyesModel;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndermanSkullBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpiderSkullBlock;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.client.particle.ParticleEngine;
import net.mehvahdjukaar.supplementaries.reg.platform.ModFluidsImpl;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.mehvahdjukaar.supplementaries.client.renderers.platform.LumiseneFluidRenderPropertiesImpl;

@EventBusSubscriber(modid = Supplementaries.MOD_ID, value = Dist.CLIENT)
public class SupplementariesForgeClient {

    @SubscribeEvent
    public static void setup(final FMLClientSetupEvent event) {
        //  event.enqueueWork(ClientRegistry::setup);
        VibeChecker.checkVibe();
    }

    @SubscribeEvent
    public static void onRegisterSkullModels(EntityRenderersEvent.CreateSkullModels event) {
        event.registerSkullModel(EndermanSkullBlock.TYPE, ClientRegistry.ENDERMAN_HEAD_MODEL, EndermanSkullModel::new,
                Supplementaries.res("textures/entity/enderman_head.png"));
        event.registerSkullModel(SpiderSkullBlock.TYPE, ClientRegistry.SPIDER_HEAD_MODEL,
                part -> new SkullWithEyesModel(part, ModTextures.SPIDER_HEAD_EYES),
                Supplementaries.res("textures/entity/spider_head.png"));
    }


    @SubscribeEvent
    public static void onAddGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, Supplementaries.res("selectable_container_item"),
                SelectableContainerItemHudImpl.getInstance()::render);

        event.registerAbove(VanillaGuiLayers.CONTEXTUAL_INFO_BAR, Supplementaries.res("cannon_charge"),
                CannonChargeHud.INSTANCE::render);

        event.registerBelow(VanillaGuiLayers.CAMERA_OVERLAYS, Supplementaries.res("slimed"),
                SlimedOverlayHud.INSTANCE::render);
    }

    @SubscribeEvent
    public static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        event.register(ClientRegistry.makeLumiseneFluidModel(), ModFluids.LUMISENE_FLUID.get());
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new LumiseneFluidRenderPropertiesImpl(), ModFluidsImpl.LUMISENE_FLUID_TYPE.get());
        event.registerBlock(new IClientBlockExtensions() {

            @Override
            public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
                return true;
            }

            @Override
            public boolean addDestroyEffects(BlockState state, Level Level, BlockPos pos, ParticleEngine manager) {
                return true;
            }
        }, ModFluids.LUMISENE_BLOCK.get());
    }


}
