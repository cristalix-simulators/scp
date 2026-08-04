package dev.matswuuu.sprukkit.database.mongo.listener;

import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinDataInitializeEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    GamePlayerService gamePlayerService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOWEST;
    }

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);

        try {
            new GamePlayerInitializeEvent<>(gamePlayer).callEvent();
        } catch (Exception e) {
            gamePlayerService.removeGamePlayer(gamePlayer.getId());
            player.kickPlayer("Failed to load data. Please try again later.");
            log.error("Failed to load data for {}", gamePlayer.getId(), e);
        }
    }

}
