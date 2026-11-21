package net.mehvahdjukaar.supplementaries.platform;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PicklePlayer;
import net.mehvahdjukaar.supplementaries.client.renderers.platform.ModSlider;
import net.mehvahdjukaar.supplementaries.client.screens.widgets.ISlider;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.common.NeoForgeConfig;

public class SuppClientPlatformStuffImpl {

    public static final ContextKey<PicklePlayer.RenderData> PICKLE_DATA = new ContextKey<>(Supplementaries.res("pickle"));

    public static ISlider createSlider(int x, int y, int width, int height, Component prefix, Component suffix,
                                       double minValue, double maxValue, double currentValue, double stepSize, int precision, boolean drawString) {
        return new ModSlider(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, stepSize, precision, drawString);
    }

    public static boolean hasFixedAO() {
        return CompatHandler.SODIUM || CompatHandler.EMBEDDIUM || NeoForgeConfig.CLIENT.experimentalForgeLightPipelineEnabled.get();
    }

    public static PicklePlayer.RenderData getPickleRenderData(EntityRenderState state) {
        return state.getRenderData(PICKLE_DATA);
    }

}
