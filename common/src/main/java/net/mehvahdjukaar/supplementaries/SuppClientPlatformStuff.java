package net.mehvahdjukaar.supplementaries;

import net.mehvahdjukaar.candlelight.api.PlatformImpl;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PicklePlayer;
import net.mehvahdjukaar.supplementaries.client.screens.widgets.ISlider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class SuppClientPlatformStuff {

    @PlatformImpl
    public static ISlider createSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue,
                                       double currentValue, double stepSize, int precision, boolean drawString) {
        throw new AssertionError();
    }

    @PlatformImpl
    public static boolean hasFixedAO() {
        throw new AssertionError();
    }


    @Nullable
    @PlatformImpl
    public static PicklePlayer.RenderData getPickleRenderData(EntityRenderState state) {
        throw new AssertionError();
    }

}
