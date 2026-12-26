package net.mehvahdjukaar.supplementaries.common.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

import java.io.InputStream;
import java.nio.file.Files;

public class ReloadConfigsCommand implements Command<CommandSourceStack> {

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandBuildContext dispatcher) {
        return Commands.literal("reload")
                .requires(cs -> cs.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .executes(new ReloadConfigsCommand());
    }

    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        try (InputStream stream = Files.newInputStream(CommonConfigs.CONFIG_HOLDER.getFullPath())) {
            CommonConfigs.CONFIG_HOLDER.loadFromBytes(stream, false);
        } catch (Exception e) {
            Supplementaries.LOGGER.error("Failed to reload configs", e);
            context.getSource().sendFailure(Component.translatable("commands.supplementaries.configs_reload_failed"));
            return 0;
        }
        CommonConfigs.CONFIG_HOLDER.sendSyncedConfigsToAllPlayers();
        context.getSource().sendSuccess(() -> Component.translatable("commands.supplementaries.configs_reloaded"), false);
        return 1;
    }
}