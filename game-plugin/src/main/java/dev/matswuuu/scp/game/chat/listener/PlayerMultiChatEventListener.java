package dev.matswuuu.scp.game.chat.listener;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.chat.GameChatService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.chat.ChatType;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.component.multichat.event.PlayerMultiChatEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerMultiChatEventListener
        implements BukkitEventListener<PlayerMultiChatEvent> {

    GameChatService chatService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(PlayerMultiChatEvent event) {
        if (event.isCancelled()) return;

        var player = event.getPlayer();
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        if (!scpPlayer.isAlive()) {
            event.setCancelled(true);
            return;
        }

        var chatData = event.getChatData();
        var chatType = ChatType.valueOf(chatData.getTag());

        var role = scpPlayer.getMetadata(SCPNBT.CAMOUFLAGE_ROLE, scpPlayer.getRole());
        var message = chatService.formatMessage(role, event.getOriginalMessage(), chatType);
        event.setOriginalMessage(message);

        var recipients = chatService.getRecipients(player, event.getRecipients(), chatType);
        event.setRecipients(recipients);

        chatService.verifyDistance(player, recipients, chatType);
    }

}
