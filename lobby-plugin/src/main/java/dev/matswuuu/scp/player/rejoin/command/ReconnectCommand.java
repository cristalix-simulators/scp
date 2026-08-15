package dev.matswuuu.scp.player.rejoin.command;

import dev.matswuuu.scp.player.rejoin.PlayerCanRejoinEventListener;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

public class ReconnectCommand extends BukkitCommand {

    private final PlayerCanRejoinEventListener rejoinEventListener;

    public ReconnectCommand(PlayerCanRejoinEventListener rejoinEventListener) {
        super("reconnect");
        this.rejoinEventListener = rejoinEventListener;
        setAllowedExecutors(CommandExecutorType.PLAYER);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        Player player = execution.getSender().getPlayer();
        if (rejoinEventListener.getPendingRejoin(player.getUniqueId()) == null) {
            player.sendMessage("Нет активного матча для возврата");
            return;
        }
        rejoinEventListener.reconnect(player);
    }

}
