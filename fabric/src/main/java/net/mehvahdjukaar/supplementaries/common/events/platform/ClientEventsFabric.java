package net.mehvahdjukaar.supplementaries.common.events.platform;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonManeuverHud;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.client.hud.SlimedOverlayHud;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PickleData;
import net.mehvahdjukaar.supplementaries.common.events.ClientEvents;
import net.mehvahdjukaar.supplementaries.common.utils.IQuiverPlayer;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.Identifier;

import java.util.List;

public class ClientEventsFabric {

    public static void init() {
        ClientEntityEvents.ENTITY_LOAD.register(ClientEvents::onEntityLoad);

        ItemTooltipCallback.EVENT.register(ClientEvents::onItemTooltip);
        Identifier latePhase = Supplementaries.res("late");
        ScreenEvents.AFTER_INIT.addPhaseOrdering(Event.DEFAULT_PHASE, latePhase);
        ScreenEvents.AFTER_INIT.register(latePhase, (m, s, x, y) -> {
            List<AbstractWidget> buttons = Screens.getWidgets(s);
            ClientEvents.addConfigButton(s, s.children(), buttons::add, buttons::remove);
        });

        ClientPreAttackCallback.EVENT.register((minecraft, localPlayer, i) -> {
            if (CannonController.onPlayerAttack()) {
                return true;
            }
            return false;
        });


        ClientTickEvents.END_CLIENT_TICK.register(ClientEvents::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((l, m) -> PickleData.onPlayerLogOff());


        HudElementRegistry.addLast(Supplementaries.res("hud"), ClientEventsFabric::onRenderHud);

    }

    private static void onRenderHud(GuiGraphicsExtractor graphics, DeltaTracker partialTicks) {
        SelectableContainerItemHud.getInstance().render(graphics, partialTicks);
        SlimedOverlayHud.INSTANCE.render(graphics, partialTicks);
        CannonManeuverHud.INSTANCE.render(graphics, partialTicks);
        //equivalent of forge event to check beybind. more efficent like this on forge
        Minecraft mc = Minecraft.getInstance();
        if (!ClientRegistry.QUIVER_KEYBIND.isUnbound() && mc.player instanceof IQuiverPlayer qe) {
            boolean keyDown = ClientRegistry.QUIVER_KEYBIND.isDown();
            if (keyDown) SelectableContainerItemHud.getInstance().setUsingKeybind(
                    qe.supplementaries$getQuiverSlot(), mc.player);
        }
    }
}
