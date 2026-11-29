package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.mehvahdjukaar.moonlight.api.integration.SableCompat;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AltimeterItem extends Item {

    public AltimeterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        VibeChecker.assertSameLevel(level, player);
        if (level.isClientSide() && ClientConfigs.Items.DEPTH_METER_CLICK.get()) {
            Position pp = SableCompat.projectOutOfSubLevel(level, Vec3.atLowerCornerOf(player.blockPosition()));

            MiscUtils.displayClientMessage(player, Component.translatable("message.supplementaries.altimeter", pp.y()), true);
            player.swing(usedHand);
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public boolean isEnabled(FeatureFlagSet enabledFeatures) {
        return super.isEnabled(enabledFeatures);
    }
}
