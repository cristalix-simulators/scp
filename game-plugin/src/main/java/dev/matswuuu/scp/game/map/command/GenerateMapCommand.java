package dev.matswuuu.scp.game.map.command;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.map.GameMapService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = MapCommand.class,
        value = @Command(
                aliases = "generate",
                permissions = "scp.map"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GenerateMapCommand {

    GameMapService mapService;
    SprukkitArenaController<SprukkitArena> arenaController;

    @CommandHandler
    public void execute(@Sender Player player,
                        String mapPath,
                        int midX, int midY, int midZ) {
        var arena = (SCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
        var gameMap = mapService.getGameMap(mapPath);
        mapService.loadMap(arena, gameMap, player.getLocation().set(midX, midY, midZ))
                .exceptionally(e -> {
                    player.sendMessage("Failed to load map %s".formatted(e.getMessage()));
                    return null;
                })
                .join();
    }

}
