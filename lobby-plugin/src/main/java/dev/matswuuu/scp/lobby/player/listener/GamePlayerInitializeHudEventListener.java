package dev.matswuuu.scp.lobby.player.listener;

import dev.matswuuu.scp.lobby.player.LobbyPlayerService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.event.player.PlayerModLoadedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeHudEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<SCPGamePlayer>> {

    LobbyPlayerService playerService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<SCPGamePlayer> event) {
        var gamePlayer = event.getGamePlayer();
        playerService.updateHud(gamePlayer);
    }

}
