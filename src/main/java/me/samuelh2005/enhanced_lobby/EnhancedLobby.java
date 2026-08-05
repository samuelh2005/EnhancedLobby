package me.samuelh2005.enhanced_lobby;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnhancedLobby implements ModInitializer {
	public static final String MOD_ID = "enhanced-lobby";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ProxyMessages.registerPayloads();
		LobbyDialogActions.register();
		ModCommands.register();
	
		ServerPlayerEvents.JOIN.register((player) -> {
			player.sendSystemMessage(Component.literal("Welcome to Miners Online, please choose a game to play. You may use the /servers command if you have closed the dialog."));
			player.openDialog(Holder.direct(LobbyDialogs.getServerListDialog(Optional.empty())));
		});

		LOGGER.info("Enhanced Lobby initialised successfully");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
