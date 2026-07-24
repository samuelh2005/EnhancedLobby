package me.samuelh2005.enhanced_lobby.mixin;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerPlayerConnection;

import static me.samuelh2005.enhanced_lobby.EnhancedLobby.MOD_ID;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.samuelh2005.enhanced_lobby.LobbyDialogs;
import me.samuelh2005.enhanced_lobby.ProxyMessages;

@Mixin(ServerCommonPacketListenerImpl.class)
public class ServerCommonPacketListenerImplMixin {
    @Inject(method = "handleCustomClickAction", at = @At("TAIL"))
    private void onCustomClickAction(ServerboundCustomClickActionPacket packet, CallbackInfo ci) {
		if (!packet.id().getNamespace().equals(MOD_ID) || !(this instanceof ServerPlayerConnection connection)) {
			return;
		}

		Optional<Tag> payload = packet.payload();
		ServerPlayer player = connection.getPlayer();

		if (payload.isPresent() && payload.get() instanceof CompoundTag tag) {
			if (packet.id().getPath().equals("connect")) {
				Optional<String> serverName = tag.getString("server");
				if (serverName.isPresent()) {
					ProxyMessages.connectToServer(player, serverName.get());
				}
			} else if (packet.id().getPath().equals("showGroup")) {
				Optional<String> groupName = tag.getString("group");
				if (groupName.isPresent()) {
					player.openDialog(Holder.direct(LobbyDialogs.getServerListDialog(Optional.empty(), groupName)));
				}
			}
		}
	}
}