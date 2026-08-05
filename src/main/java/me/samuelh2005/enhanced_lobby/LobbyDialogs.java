package me.samuelh2005.enhanced_lobby;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import me.samuelh2005.dialog_lib.BuiltInClickActions;
import me.samuelh2005.server_announce.ServerAnnounce;
import me.samuelh2005.server_announce.Types.Server;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogAction;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.NoticeDialog;
import net.minecraft.server.dialog.action.StaticAction;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.PlainMessage;
import static me.samuelh2005.enhanced_lobby.EnhancedLobby.id;

public class LobbyDialogs {
    public static StaticAction encodeClickEvent(String type, CompoundTag nbt) {
        return new StaticAction(new ClickEvent.Custom(id(type), Optional.of(nbt)));
    }

    public static StaticAction encodeClickEvent(Identifier type, CompoundTag nbt) {
        return new StaticAction(new ClickEvent.Custom(type, Optional.of(nbt)));
    }

    private static void appendServersToDialog(List<Server> servers, List<ActionButton> actions) {
        for (Server server : servers) {
            CompoundTag nbt = new CompoundTag();
            nbt.putString("server", server.name());
            actions.add(new ActionButton(
                new CommonButtonData(Component.literal(server.name()), 150),
                Optional.of(encodeClickEvent("connect", nbt))
            ));
        }
    }

    public static Dialog getServerListDialog(Optional<String> activeGroup) {
        // 1. Sort servers into groups / ungrouped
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
        List<DialogBody> body = new ArrayList<>();

        // 2. Show only the servers in the active group
        if (activeGroup.isPresent()) {
            String rawGroup = activeGroup.get();
            if (groups.containsKey(rawGroup)) {
                List<Server> serverGroup = groups.get(rawGroup);
                appendServersToDialog(serverGroup, actions);
            }
        // 3. Fallback path: Show groups and ungrouped servers
        } else {
            // Show group names first
            for (String group : groups.keySet()) {
                CompoundTag nbt = new CompoundTag();
                nbt.putString("command", "servers group "+group);
                actions.add(new ActionButton(
                    new CommonButtonData(Component.literal(group), 150),
                    Optional.of(encodeClickEvent(BuiltInClickActions.SECRET_COMMAND, nbt))
                ));
            }

            // Show ungrouped servers last
            appendServersToDialog(ungroupedServers, actions);
        }

        // 4. Build the final dialog, create the back button, choose between NoticeDialog or MultiActionDialog
        // depending if we have a set of actions.
        // - If we provide empty actions, the packet encode will fail, kicking the player.
        CompoundTag backNbt = new CompoundTag();
        backNbt.putString("command", "servers");
        ActionButton backBtn = new ActionButton(new CommonButtonData(Component.translatable("gui.back"), 150),
                    activeGroup.map(x -> encodeClickEvent(BuiltInClickActions.SECRET_COMMAND, backNbt)));

        CommonDialogData common = new CommonDialogData(
            Component.literal("Server List"),
            Optional.empty(),
            true,
            false,
            DialogAction.CLOSE,
            body,
            List.of()
        );

        if (actions.size() <= 0) {
            body.add(new PlainMessage(Component.literal("No servers available."), 150));
            return new NoticeDialog(common, backBtn);
        }

        return new MultiActionDialog(common, actions, Optional.of(backBtn), 1);
    }
}
