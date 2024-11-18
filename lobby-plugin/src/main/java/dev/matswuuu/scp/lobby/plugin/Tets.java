package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.map.IMapService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Tets {

    GameWorldService gameWorldService;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        for (var v : gameWorldService.getGameWorlds().values())
            event.getPlayer().teleport(new Location(v.getWorld(), 0, 100, 0));
        event.getPlayer().setGameMode(GameMode.CREATIVE);
    }

}
