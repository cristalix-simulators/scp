package dev.matswuuu.scp.lobby.player.command.xp;

import dev.matswuuu.scp.lobby.player.LobbyPlayerService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = XpCommand.class,
        value = @Command(
                aliases = "add",
                permissions = AddXpCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AddXpCommand {

    public static final String PERMISSION = XpCommand.PERMISSION + ".add";

    LobbyPlayerService playerService;

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) Player target,
                        int xp) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
        playerService.addXp(gamePlayer, xp);
    }

}
