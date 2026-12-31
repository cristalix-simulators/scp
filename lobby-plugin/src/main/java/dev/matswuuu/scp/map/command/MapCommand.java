package dev.matswuuu.scp.map.command;

import ru.cristalix.core.commander.BukkitCommand;

public class MapCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.map";

    public MapCommand() {
        super("map");
//        setPermission(PERMISSION);
        addSubCommand(new SetMapCommand());
    }

}
