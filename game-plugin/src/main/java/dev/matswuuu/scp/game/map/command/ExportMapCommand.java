package dev.matswuuu.scp.game.map.command;

import dev.matswuuu.scp.game.map.GameMapService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.spigotmc.AsyncCatcher;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = MapCommand.class,
        value = @Command(
                aliases = "export",
                permissions = "scp.map"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ExportMapCommand {

    GameMapService mapService;

    @CommandHandler
    public void execute(@Sender Player player,
                        String blocksConfig) {
        mapService.exportScheme(blocksConfig).thenAccept(url ->
                player.sendMessage("§c>>> Exported to %s".formatted(url)));
    }

}
