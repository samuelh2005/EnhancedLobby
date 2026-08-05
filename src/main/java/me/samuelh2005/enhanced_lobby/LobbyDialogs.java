package me.samuelh2005.enhanced_lobby;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.parsers.TagParser;
import me.samuelh2005.dialog_lib.BuiltInClickActions;
import me.samuelh2005.server_announce.ServerAnnounce;
import me.samuelh2005.server_announce.Types.Server;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

    public static Component getServerName(Server server) {
        // TODO: add sprite for server icon
        if (server.tags().containsKey("enhanced_lobby.display_name")) {
            String displayName = server.tags().get("enhanced_lobby.display_name");
            Component result = TagParser.SIMPLIFIED_TEXT_FORMAT.parseComponent(displayName, ParserContext.of());
            return result;
        }
        return Component.literal(server.name());
    }

    public static Component getServerTooltip(Server server) {
        MutableComponent tooltip = Component.empty();

        Component header = Component.literal(server.name()).withStyle(ChatFormatting.UNDERLINE);
        tooltip.append(header);

        if (server.tags().containsKey("enhanced_lobby.description")) {
            String rawDescription = server.tags().get("enhanced_lobby.description");
            Component description = TagParser.SIMPLIFIED_TEXT_FORMAT.parseComponent("\n\n"+rawDescription, ParserContext.of());
            tooltip.append(description);
        }

        // TODO: display player count and status once API gets it

        return tooltip;
    }

    private static void appendServersToDialog(List<Server> servers, List<ActionButton> actions) {
        for (Server server : servers) {
            CompoundTag nbt = new CompoundTag();
            nbt.putString("server", server.name());
            actions.add(new ActionButton(
                new CommonButtonData(
                    getServerName(server),
                    Optional.of(getServerTooltip(server)),
                    150
                ),
                Optional.of(encodeClickEvent("connect", nbt))
            ));
        }
    }

    public static Dialog getServerListDialog(Optional<String> activeGroup) {
        // 1. Sort servers into groups / ungrouped
        List<Server> allServers = ServerAnnounce.INSTANCE.getServerCache().getServers();

        List<ActionButton> actions = new ArrayList<>();
        List<DialogBody> body = new ArrayList<>();

        // 2. Show only the servers in the active group
        if (activeGroup.isPresent()) {
            // TODO: use custom group tags
        // 3. Fallback path: Show groups and ungrouped servers
        } else {
            // Show ungrouped servers last
            appendServersToDialog(allServers, actions);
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
