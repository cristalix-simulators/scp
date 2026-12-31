package dev.matswuuu.scp.chat;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.chat.config.ChatConfig;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.util.HudUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.multichat.data.ChatData;
import gg.cristalix.wada.component.multichat.event.PlayerMultiChatEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.chat.IChatView;
import ru.cristalix.core.event.AsyncPlayerChatEvent;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.tab.ITabService;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class GameChatService implements GameLifecycle {

    private final IArenaController<IArena> arenaController;
    private final ConfigSupplier<ChatConfig> chatConfig;

    public GameChatService(IArenaController<IArena> arenaController,
                           ConfigSupplier<ChatConfig> chatConfig) {
        this.arenaController = arenaController;
        this.chatConfig = chatConfig;
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var multiChatManager = Wada.get().getMultiChatManager();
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

        EventContext context = arena.getContext();
        context.subscribe(PlayerMultiChatEvent.class, EventPriority.MONITOR, event -> {
            if (event.isCancelled()) return;

            var player = event.getPlayer();
            SCPSessionPlayer scpPlayer = player.getBungeePlayer();
            if (!scpPlayer.isAlive()) {
                event.setCancelled(true);
                return;
            }

            var chatData = event.getChatData();
            var chatType = ChatType.valueOf(chatData.getTag());

            var role = scpPlayer.getMetadata(SCPNBT.CAMOUFLAGE_ROLE, scpPlayer.getRole());
            var message = formatMessage(role, event.getOriginalMessage(), chatType);
            event.setOriginalMessage(message);

            var recipients = getRecipients(player, event.getRecipients(), chatType);
            event.setRecipients(recipients);

            verifyDistance(player, recipients, chatType);
        });
    }

    @Override
    public void stop(GameSCPArena arena) {
        var multiChatManager = Wada.get().getMultiChatManager();
        var chatMap = arena.getChats();
        multiChatManager.removeChats(chatMap.values().toArray(ChatData[]::new));
    }

    public void initializeChats(SCPSessionPlayer scpPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        Objects.requireNonNull(arena, "arena is null");

        var player = scpPlayer.getPlayer();
        var role = scpPlayer.getRole();
        var chats = role.getChats().stream()
                .map(chatType -> arena.getChats().get(chatType).getChatId())
                .toArray(UUID[]::new);

        var multiChatManager = Wada.get().getMultiChatManager();
        multiChatManager.removeAll(player);
        multiChatManager.addPlayerToChats(player, chats);
    }

    public int getMaxDistance(ChatType chatType) {
        return chatConfig.get().getMaxDistance().get(chatType);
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
                    .filter(recipient ->
                            recipient.getLocation().getWorld() == senderLoc.getWorld() &&
                                    recipient.getLocation().distanceSquared(senderLoc) <= maxDistance)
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
        var multiChatManager = Wada.get().getMultiChatManager();
        multiChatManager.sendChatMessage(chatId, components);
    }

}
