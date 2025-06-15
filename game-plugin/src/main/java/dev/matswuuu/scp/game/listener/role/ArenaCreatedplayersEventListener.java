package dev.matswuuu.scp.game.listener.role;

import dev.matswuuu.scp.game.SCPArena;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.ProfileUtil;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaCreatedplayersEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SCPArena>> {

    @Override
    public void onEvent(PlayerJoinArenaEvent<SCPArena> event) {
        var arena = event.getArena();
        var players = arena.getMetadata().get("players");

        var player = event.getPlayer();
        var settings = ProfileUtil.getProperties(player.getPlayerProfile(), "scp.player");

    }

}
