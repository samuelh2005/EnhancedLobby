package me.samuelh2005.enhanced_lobby;

import me.samuelh2005.advanced_interaction_events.event.EventData;
import me.samuelh2005.advanced_interaction_events.handler.EventHandlerType;
import net.minecraft.core.Registry;

public class LobbyDialogActions {
    public static final ConnectServerHandler CONNECT_SERVER = register("connect_server", new ConnectServerHandler());

    private static <T extends EventHandlerType<? extends EventData>> T register(String name, T eventHandlerType) {
        return Registry.register(EventHandlerType.REGISTRY, EnhancedLobby.id(name), eventHandlerType);
    }

    public static void register() {
        // Do nothing apart from initialise statics.
    }
}
