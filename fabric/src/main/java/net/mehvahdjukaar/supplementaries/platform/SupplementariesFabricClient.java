package net.mehvahdjukaar.supplementaries.platform;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.common.events.ClientEvents;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.material.Fluid;

public class SupplementariesFabricClient implements ClientModInitializer {

    private static boolean firstScreenShown = false;

    public static void init() {
        ClientRegistry.init();
        ClientHelper.addFluidModelRegistration(event -> {
            Fluid lumisene = ModFluids.LUMISENE_FLUID.get();
            event.register(ClientRegistry.makeLumiseneFluidModel(), lumisene, lumisene);
        });
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!firstScreenShown && screen instanceof TitleScreen) {
                ClientEvents.onFirstScreen(screen);
                firstScreenShown = true;
            }
        });
    }

    @Override
    public void onInitializeClient() {
    }


}
