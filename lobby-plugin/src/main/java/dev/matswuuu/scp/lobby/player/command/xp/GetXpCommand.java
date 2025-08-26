package dev.matswuuu.scp.lobby.player.command.xp;

import dev.matswuuu.scp.lobby.player.LobbyPlayerService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = XpCommand.class,
        value = @Command(
                aliases = "get",
                permissions = GetXpCommand.PERMISSION
        )
)
@Component
public class GetXpCommand {

    public static final String PERMISSION = XpCommand.PERMISSION + ".get";

    @CommandHandler
    public void execute(@Sender CommandSender commandSender,
                        @Completer(PlayerCompleterHandler.class) Player target) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
        commandSender.sendMessage(String.valueOf(gamePlayer.getXp()));
    }

}
