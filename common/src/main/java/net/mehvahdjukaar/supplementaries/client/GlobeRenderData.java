package net.mehvahdjukaar.supplementaries.client;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public interface GlobeRenderData {
    GlobeManager.Model getModel(boolean sepia);

    @NotNull
    Identifier getTexture(boolean sepia);

}