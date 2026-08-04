package dev.matswuuu.sprukkit.database.mongo.listener;

import dev.matswuuu.sprukkit.database.exception.GamePlayeUnloadException;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitDataUnloadEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    GamePlayerService gamePlayerService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        if (gamePlayer == null) return;

        try {
            new GamePlayerQuitEvent<>(gamePlayer).callEvent();
            gamePlayerService.unloadGamePlayer(gamePlayer.getId()).subscribe();
        } catch (GamePlayeUnloadException e) {
            log.error("Failed to unload kicked player {}", gamePlayer.getId(), e);
        }
    }

}
