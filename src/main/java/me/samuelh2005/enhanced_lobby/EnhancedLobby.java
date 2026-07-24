package me.samuelh2005.enhanced_lobby;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnhancedLobby implements ModInitializer {
	public static final String MOD_ID = "enhanced-lobby";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");

		ProxyMessages.registerPayloads();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("servers").executes(context -> {
				ServerPlayer player = context.getSource().getPlayerOrException();

				player.openDialog(Holder.direct(LobbyDialogs.getServerListDialog(Optional.empty(), Optional.empty())));

				return 1;
			}));
		});

		ServerPlayerEvents.JOIN.register((player) -> {
			player.sendSystemMessage(Component.literal("Welcome to Miners Online, please choose a game to play. You may use the /servers command if you have closed the dialog."));
			player.openDialog(Holder.direct(LobbyDialogs.getServerListDialog(Optional.empty(), Optional.empty())));
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
