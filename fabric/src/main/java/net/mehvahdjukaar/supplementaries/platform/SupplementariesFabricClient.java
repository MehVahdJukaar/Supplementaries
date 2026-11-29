package net.mehvahdjukaar.supplementaries.platform;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.mehvahdjukaar.supplementaries.common.events.ClientEvents;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.gui.screens.TitleScreen;

public class SupplementariesFabricClient implements ClientModInitializer {

    private static boolean firstScreenShown = false;

    public static void init() {
        ClientRegistry.init();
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
