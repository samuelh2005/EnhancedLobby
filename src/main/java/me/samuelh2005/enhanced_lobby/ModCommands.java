package me.samuelh2005.enhanced_lobby;

import java.util.Optional;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;

public class ModCommands {
    public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(
                Commands.literal("servers").executes(ModCommands::executeServersCommand)
                .then(
                    Commands.literal("group").then(
                        Commands.argument("groupName", StringArgumentType.greedyString())
                        .executes(ModCommands::executeServersGroupCommand)
                    )
                )
            );
		});
    }

    private static int executeServersCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        player.openDialog(Holder.direct(LobbyDialogs.getServerListDialog(Optional.empty())));
        return 1;
    }

    private static int executeServersGroupCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String groupName = StringArgumentType.getString(context, "groupName");
        player.openDialog(Holder.direct(LobbyDialogs.getServerListDialog(Optional.of(groupName))));
        return 1;
    }
}
