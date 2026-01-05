package dev.matswuuu.scp.game.role.reborn.listener;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.reborn.RebornService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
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
public class PlayerDeathRebornEventListener
        implements ArenaEventListener<PlayerDeathEvent, GameSCPArena> {

    RebornService rebornService;

    @Override
    public void onEvent(PlayerDeathEvent event, GameSCPArena arena) {
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getEntity());
        rebornService.changeDeathProbability(arena, scpPlayer);

        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            rebornService.changeTiedProbability(scpPlayer, false);
        }
    }

}
