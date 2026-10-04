package net.mehvahdjukaar.supplementaries.common.items.tooltip_components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueInput;

public record PaintingTooltip(PaintingVariant data) implements TooltipComponent {

    public static PaintingTooltip create(CustomData customData) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;
        var input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), customData.copyTag());
        return VariantUtils.readVariant(input, Registries.PAINTING_VARIANT)
                .map(v -> new PaintingTooltip(v.value())).orElse(null);
    }
}
