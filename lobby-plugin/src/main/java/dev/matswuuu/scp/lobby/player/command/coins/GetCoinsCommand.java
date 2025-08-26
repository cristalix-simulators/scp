package dev.matswuuu.scp.lobby.player.command.coins;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = CoinsCommand.class,
        value = @Command(
                aliases = "get",
                permissions = GetCoinsCommand.PERMISSION
        )
)
@Component
public class GetCoinsCommand {

    public static final String PERMISSION = CoinsCommand.PERMISSION + ".get";

    @CommandHandler
    public void execute(@Sender CommandSender commandSender,
                        @Completer(PlayerCompleterHandler.class) Player target) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
        commandSender.sendMessage(String.valueOf(gamePlayer.getCoins()));
    }

}
