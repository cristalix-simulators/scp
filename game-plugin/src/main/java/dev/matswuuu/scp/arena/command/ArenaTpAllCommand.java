package dev.matswuuu.scp.arena.command;

import dev.matswuuu.scp.arena.GameSCPArena;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;

public class ArenaTpAllCommand extends BukkitCommand {

    private final IArenaController<IArena> arenaController;

    public ArenaTpAllCommand(IArenaController<IArena> arenaController) {
        super("arena-tp-all");
        this.arenaController = arenaController;
        setPermission("scp.arena.tp.all");
        setAllowedExecutors(CommandExecutorType.PLAYER);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var player = execution.getSender().getPlayer();
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
        if (arena == null) {
            player.sendMessage("No arena found");
            return;
        }

        for (var p : arena.getPlayers()) {
            p.teleport(player);
        }
    }

}
