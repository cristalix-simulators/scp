package dev.matswuuu.scp.game.chat;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.chat.configuration.ChatProperties;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.chat.ChatType;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.multichat.data.ChatData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@EnableConfigurationProperties(ChatProperties.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameChatService implements GameLifecycle {

    SprukkitArenaController<SprukkitArena> arenaController;
    Wada wada;
    ChatProperties chatProperties;

    @Override
    public void preinitialize(GameSCPArena arena) {
        var multiChatManager = wada.getMultiChatManager();
        var chatMap = arena.getChats();

        for (var chatType : ChatType.values()) {
            var chatData = ChatData.builder()
                    .chatId(UUID.randomUUID())
                    .tag(chatType.name())
                    .displayName(chatType.getDisplayName())
                    .shortName(chatType.getDisplayName())
                    .build();
            chatMap.put(chatType, chatData);
            multiChatManager.createChats(chatData);
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        var multiChatManager = wada.getMultiChatManager();
        var chatMap = arena.getChats();
        multiChatManager.removeChats(chatMap.values().toArray(ChatData[]::new));
    }

    public void initializeChats(SCPSessionPlayer scpPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        Objects.requireNonNull(arena, "arena is null");

        System.out.println(arena.getChats());

        var player = scpPlayer.getPlayer();
        var role = scpPlayer.getRole();
        var chats = role.getChats().stream()
                .map(chatType -> arena.getChats().get(chatType).getChatId())
                .toArray(UUID[]::new);

        var multiChatManager = wada.getMultiChatManager();
        multiChatManager.removeAll(player);
        multiChatManager.addPlayerToChats(player, chats);
    }

    public int getMaxDistance(ChatType chatType) {
        return chatProperties.getMaxDistance().get(chatType);
    }

    public CompletableFuture<BaseComponent[]> formatMessage(Role role,
                                                            CompletableFuture<BaseComponent[]> message,
                                                            ChatType chatType) {
        return message.thenApply(components -> {
            var list = new ArrayList<>(List.of(components));

            var tagComponent = new TranslatableComponent(chatType.getTag());
            list.addFirst(tagComponent);

            var roleComponent = new TranslatableComponent(role.getLocalizedName());
            list.add(1, roleComponent);

            var spacerComponent = new TranslatableComponent(" ");
            list.add(2, spacerComponent);

            return list.toArray(BaseComponent[]::new);
        });
    }

    public Collection<? extends Player> getRecipients(Player sender,
                                                      Collection<? extends Player> recipients,
                                                      ChatType chatType) {
        var senderLoc = sender.getLocation();
        var maxDistance = getMaxDistance(chatType);
        if (maxDistance > 0) {
            return recipients.stream()
                    .filter(recipient -> recipient.getLocation().distanceSquared(senderLoc) <= maxDistance)
                    .toList();
        } else {
            return recipients;
        }
    }

    public void verifyDistance(Player sender,
                               Collection<? extends Player> recipients,
                               ChatType chatType) {
        var maxDistance = getMaxDistance(chatType);
        if (recipients.size() == 1 && maxDistance > 0) { // If the sender is the only recipient
            HudUtil.sendMessage(SCPi18n.SCP_CHAT_NO_RECIPIENTS, sender, maxDistance);
        }
    }

    public void sendMessage(Player sender,
                            ChatType chatType,
                            BaseComponent[] components) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(sender.getUniqueId());
        assert arena != null;

        var chatId = arena.getChats().get(chatType).getChatId();
        var multiChatManager = wada.getMultiChatManager();
        multiChatManager.sendChatMessage(chatId, components);
    }

}
