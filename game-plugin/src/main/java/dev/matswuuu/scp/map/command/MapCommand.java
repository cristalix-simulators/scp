package dev.matswuuu.scp.map.command;

import dev.matswuuu.scp.map.SCPMapService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;

public class MapCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.map";

    public MapCommand(SCPMapService mapService,
                      IArenaController<IArena> arenaController) {
        super("map");
        setPermission(PERMISSION);
        addSubCommand(new ExportMapCommand(mapService));
        addSubCommand(new GenerateMapCommand(mapService, arenaController));
    }

}
