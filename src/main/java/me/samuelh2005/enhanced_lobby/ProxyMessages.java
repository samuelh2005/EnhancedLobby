package me.samuelh2005.enhanced_lobby;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class ProxyMessages {

    public static final Identifier BUNGEE_CHANNEL =
            Identifier.fromNamespaceAndPath("bungeecord", "main");

    public record RawPayload(byte[] data) implements CustomPacketPayload {

        public static final Type<RawPayload> TYPE = new Type<>(BUNGEE_CHANNEL);

        // No length prefix - the outer packet framing already bounds the payload,
        // exactly like vanilla's DiscardedPayload does when it just skipBytes()'s
        // whatever is left in the buffer.
        public static final StreamCodec<RegistryFriendlyByteBuf, RawPayload> CODEC =
                CustomPacketPayload.codec(
                        (RawPayload payload, RegistryFriendlyByteBuf buf) -> buf.writeBytes(payload.data()),
                        (RegistryFriendlyByteBuf buf) -> {
                            byte[] data = new byte[buf.readableBytes()];
                            buf.readBytes(data);
                            return new RawPayload(data);
                        }
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(RawPayload.TYPE, RawPayload.CODEC);
    }

    public static void connectToServer(ServerPlayer player, String serverName) {
        EnhancedLobby.LOGGER.info("Connecting player {} to server {}", player.getName().getString(), serverName);

        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Connect");
        out.writeUTF(serverName);

        ServerPlayNetworking.send(player, new RawPayload(out.toByteArray()));
    }
}