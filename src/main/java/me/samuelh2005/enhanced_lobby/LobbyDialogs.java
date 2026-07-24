package me.samuelh2005.enhanced_lobby;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import me.samuelh2005.server_announce.ServerAnnounce;
import me.samuelh2005.server_announce.Types.Server;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogAction;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.action.StaticAction;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.PlainMessage;
import static me.samuelh2005.enhanced_lobby.EnhancedLobby.id;

public class LobbyDialogs {
    public static ClickEvent.Custom encodeClickEvent(String type, CompoundTag nbt) {
        return new ClickEvent.Custom(id(type), Optional.of(nbt));
    }

    public static Dialog getServerListDialog(Optional<Holder<Dialog>> returnDialog, Optional<String> activeGroup) {
        List<Server> allServers = ServerAnnounce.INSTANCE.getServerCache().getServers();

        List<Server> ungroupedServers = new ArrayList<>();
        Map<String, List<Server>> groups = new HashMap<>();

        for (Server server : allServers) {
            String group = ServerAnnounce.INSTANCE.getServerCache().getGroupForServer(server);
            if (group == null) {
                ungroupedServers.add(server);
            } else {
                groups.computeIfAbsent(group, k -> new ArrayList<>()).add(server);
            }
        }

        List<ActionButton> actions = new ArrayList<>();

        if (!activeGroup.isPresent()) {
            // Show group names first
            for (String group : groups.keySet()) {
                CompoundTag nbt = new CompoundTag();
                nbt.putString("group", group);
                actions.add(new ActionButton(
                    new CommonButtonData(Component.literal(group), 150),
                    Optional.of(new StaticAction(encodeClickEvent("showGroup", nbt)))
                ));
            }

            // Show ungrouped servers last
            for (Server server : ungroupedServers) {
                CompoundTag nbt = new CompoundTag();
                nbt.putString("server", server.name());
                actions.add(new ActionButton(
                    new CommonButtonData(Component.literal(server.name()), 150),
                    Optional.of(new StaticAction(encodeClickEvent("connect", nbt)))
                ));
            }
        } else {
            List<Server> serversInGroup = groups.get(activeGroup.get());
            if (serversInGroup != null) {
                for (Server server : serversInGroup) {
                    CompoundTag nbt = new CompoundTag();
                    nbt.putString("server", server.name());
                    actions.add(new ActionButton(
                        new CommonButtonData(Component.literal(server.name()), 150),
                        Optional.of(new StaticAction(encodeClickEvent("connect", nbt)))
                    ));
                }
            }
        }

        List<DialogBody> body = new ArrayList<>();
        if (actions.size() <= 0) {
            body.add(new PlainMessage(Component.literal("No servers available."), 150));
        }

        return new MultiActionDialog(
            new CommonDialogData(Component.literal("Server List"), Optional.empty(),
                true, true, DialogAction.CLOSE, body, List.of()),
                actions,
                Optional.of(new ActionButton(new CommonButtonData(Component.translatable("gui.back"), 150),
                    returnDialog.map(x -> new StaticAction(new ClickEvent.ShowDialog(x))))),
            1);
    }
}
