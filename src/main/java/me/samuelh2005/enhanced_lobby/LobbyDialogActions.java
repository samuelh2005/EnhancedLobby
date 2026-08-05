package me.samuelh2005.enhanced_lobby;

import static me.samuelh2005.enhanced_lobby.EnhancedLobby.LOGGER;

import java.util.Optional;

import me.samuelh2005.dialog_lib.ClickAction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public class LobbyDialogActions {
    public static final Identifier CONNECT_SERVER = ClickAction.register(
        EnhancedLobby.id("connect"),
        (player, server, payload) -> {
            if (payload.isPresent() && payload.get() instanceof CompoundTag tag) {
                Optional<String> serverName = tag.getString("server");
                if (serverName.isPresent()) {
                    ProxyMessages.connectToServer(player, serverName.get());
                } else {
                    LOGGER.warn("Received connect_server with an empty or invalid server");
                }
            } else {
                LOGGER.warn("Received connect_server with invalid payload");
            }
        }
    );

    public static void register() {
        // Do nothing apart from initialise statics.
    }
}
