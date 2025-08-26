package dev.matswuuu.scp.lobby.player.command.coins;

import dev.matswuuu.scp.lobby.player.LobbyPlayerService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = CoinsCommand.class,
        value = @Command(
                aliases = "add",
                permissions = AddCoinsCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AddCoinsCommand {

    public static final String PERMISSION = CoinsCommand.PERMISSION + ".add";

    LobbyPlayerService playerService;

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) Player target,
                        int coins) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
        playerService.addCoins(gamePlayer, coins);
    }

}
