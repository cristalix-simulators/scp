package dev.matswuuu.scp.game.listener.role;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.ProfileUtil;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaCreatedPlayersEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SprukkitArena>> {

    @Override
    public void onEvent(PlayerJoinArenaEvent<SprukkitArena> event) {
        var arena = event.getArena();

        var player = event.getPlayer();
        var settings = ProfileUtil.getProperties(player.getPlayerProfile(), "scp.player");

    }

}
