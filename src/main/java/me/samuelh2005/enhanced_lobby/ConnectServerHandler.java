package me.samuelh2005.enhanced_lobby;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.samuelh2005.advanced_interaction_events.handler.ClickActionHandler;
import me.samuelh2005.advanced_interaction_events.event.EventData;
import me.samuelh2005.advanced_interaction_events.handler.EventHandlerType;
import me.samuelh2005.enhanced_lobby.ConnectServerHandler.ConnectServerData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class ConnectServerHandler extends EventHandlerType<ConnectServerData> implements ClickActionHandler<ConnectServerData> {
    public static final MapCodec<ConnectServerData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("serverName").forGetter(ConnectServerData::serverName)
    ).apply(instance, ConnectServerData::new));

    public record ConnectServerData(String serverName) implements EventData {
        @Override
        public EventHandlerType<? extends EventData> getType() {
            return LobbyDialogActions.CONNECT_SERVER;
        }
    }

    @Override
    public MapCodec<ConnectServerData> codec() {
        return CODEC;
    }

    @Override
    public void handleClickAction(MinecraftServer server, ServerPlayer player, ConnectServerData data) {
        EnhancedLobby.LOGGER.info("Received connect_server action for server: {} for player: {}", data.serverName(), player.getName().getString());
        ProxyMessages.connectToServer(player, data.serverName());
    }
}
