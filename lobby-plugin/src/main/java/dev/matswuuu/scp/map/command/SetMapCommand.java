package dev.matswuuu.scp.map.command;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;

public class SetMapCommand extends BukkitCommand {

    private static final String REGEX = "^(https://|http://|classpath:).+\\.json$";
    public static final String PERMISSION = "%s.set".formatted(MapCommand.PERMISSION);

    private final PlayerArgument target = new PlayerArgument("target");
    private final StringArgument mapPath = new StringArgument("mapPath");

    public SetMapCommand() {
        super("set");
        target.setRequired(false);
        setArguments(target, mapPath);
    }

    public static boolean isValidPath(String path) throws UnknownHostException {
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

    @Override
    protected void onHandle(BukkitCommandExecution execution) throws Exception {
        var targetInfo = execution.<PlayerArgumentInfo>getArgumentValue(target);
        Player targetPlayer = targetInfo == null ? null : targetInfo.getPlayer();
        if (targetPlayer == null) targetPlayer = execution.getSender().getPlayer();
        if (targetPlayer == null) {
            execution.getSender().sendMessage("Target not found");
            return;
        }

        var mapPathValue = execution.getArgumentValue(mapPath);
        if (mapPathValue.equals("null")) mapPathValue = null;

        if (mapPathValue != null && !isValidPath(mapPathValue)) {
            execution.getSender().sendMessage("Invalid map path");
            return;
        }

        SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
        gamePlayer.setChosenMap(mapPathValue);
    }

}
