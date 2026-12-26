package net.mehvahdjukaar.supplementaries.integration;

import mcjty.theoneprobe.TheOneProbe;
import mcjty.theoneprobe.api.IProbeConfig;
import mcjty.theoneprobe.api.IProbeConfigProvider;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeHitEntityData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.AbstractPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SafeBlockTile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TheOneProbeCompat implements IProbeConfigProvider {

    public static void setup() {
        TheOneProbe.theOneProbeImp.registerProbeConfigProvider(new TheOneProbeCompat());
    }

    @Override
    public void getProbeConfig(IProbeConfig config, Player player, Level level, Entity entity, IProbeHitEntityData data) {
    }

    @Override
    public void getProbeConfig(IProbeConfig config, Player player, Level level, BlockState state, IProbeHitData data) {
        var te = level.getBlockEntity(data.getPos());
        if ((te instanceof SafeBlockTile safe && !safe.canOpen(player)) ||
                (te instanceof AbstractPresentBlockTile present && !present.canSeeContents(player))) {
            config.showChestContents(IProbeConfig.ConfigMode.NOT);
        }
    }
}
