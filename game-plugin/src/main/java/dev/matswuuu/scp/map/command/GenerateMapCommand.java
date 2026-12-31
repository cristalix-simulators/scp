package dev.matswuuu.scp.map.command;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.map.SCPMapService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.IntegerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;

public class GenerateMapCommand extends BukkitCommand {

    private final SCPMapService mapService;
    private final IArenaController<IArena> arenaController;
    private final StringArgument mapPath = new StringArgument("mapPath");
    private final IntegerArgument midX = new IntegerArgument("midX");
    private final IntegerArgument midY = new IntegerArgument("midY");
    private final IntegerArgument midZ = new IntegerArgument("midZ");

    public GenerateMapCommand(SCPMapService mapService,
                              IArenaController<IArena> arenaController) {
        super("generate");
        this.mapService = mapService;
        this.arenaController = arenaController;
        setPermission(MapCommand.PERMISSION);
        setAllowedExecutors(CommandExecutorType.PLAYER);
        setArguments(mapPath, midX, midY, midZ);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var player = execution.getSender().getPlayer();
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
        var gameMap = mapService.getGameMap(execution.getArgumentValue(mapPath));
//        mapService.loadMap(arena, gameMap, player.getLocation().set(
//                execution.getArgumentValue(midX),
//                execution.getArgumentValue(midY),
//                execution.getArgumentValue(midZ)))
//                .exceptionally(e -> {
//                    player.sendMessage("Failed to load map %s".formatted(e.getMessage()));
//                    return null;
//                })
//                .join();
    }

}
