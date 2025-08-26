package dev.matswuuu.scp.game.role.reborn.listener;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.reborn.RebornService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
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
        implements ArenaEventListener<PlayerDeathEvent, SCPArena> {

    RebornService rebornService;

    @Override
    public void onEvent(PlayerDeathEvent event, SCPArena arena) {
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getEntity());
        rebornService.increaseDeathProbability(arena, scpPlayer);
    }

}
