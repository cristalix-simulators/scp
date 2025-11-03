package dev.matswuuu.scp.lobby.map.command;


import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.scp.lobby.role.command.RoleCommand;
import dev.matswuuu.scp.lobby.role.command.RoleCompleter;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;

@SubCommand(
        parent = MapCommand.class,
        value = @Command(
                aliases = "set"
//                ,
//                permissions = SetMapCommand.PERMISSION
        )
)
@Component
public class SetMapCommand {

    private static final String REGEX = "^(https://|http://|classpath:).+\\.json$";
    public static final String PERMISSION = "%s.set".formatted(MapCommand.PERMISSION);

    @SneakyThrows
    public static boolean isValidPath(String path) {
        var host = URI.create(path).getHost();
        if (!host.equals("tmpfiles.org")) {
            throw new SecurityException("Access to this host is not allowed");
        }

        var address = InetAddress.getByName(host);
        if (address.isAnyLocalAddress() ||
                address.isLoopbackAddress() ||
                address.isSiteLocalAddress() ||
                address.isLinkLocalAddress()) {
            throw new SecurityException("SSRF protection: internal IPs not allowed");
        }

        return path.matches(REGEX);
    }

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) Player target,
                        String mapPath) {
        if (target == null && sender instanceof Player player) {
            target = player;
        } else if (!(sender instanceof Player)) {
            sender.sendMessage("Target not found");
            return;
        }

        mapPath = mapPath.equals("null") ? null : mapPath;
        if (mapPath != null && !isValidPath(mapPath)) {
            sender.sendMessage("Invalid map.yml path");
            return;
        }

        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
        gamePlayer.setChosenMap(mapPath);
    }

}