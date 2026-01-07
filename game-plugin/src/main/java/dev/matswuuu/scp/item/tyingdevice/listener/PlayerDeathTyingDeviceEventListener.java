package dev.matswuuu.scp.item.tyingdevice.listener;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.item.tyingdevice.TyingDeviceService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.multiarena.event.ArenaEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDeathTyingDeviceEventListener
        implements ArenaEventListener<PlayerDeathEvent, GameSCPArena> {

    TyingDeviceService tyingDeviceService;

    @Override
    public void onEvent(PlayerDeathEvent event, GameSCPArena arena) {
        var gamePlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getEntity());
        tyingDeviceService.untieAll(arena, gamePlayer);
    }

}
