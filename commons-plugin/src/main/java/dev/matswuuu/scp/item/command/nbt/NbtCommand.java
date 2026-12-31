package dev.matswuuu.scp.item.command.nbt;

import ru.cristalix.core.commander.BukkitCommand;

public class NbtCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.admin.nbt";

    public NbtCommand(GetNbtTagsCommand getNbtTagsCommand,
                      GetAllNbtListCommand getAllNbtListCommand) {
        super("nbt");
        setPermission(PERMISSION);
        addSubCommand(getNbtTagsCommand);
        addSubCommand(getAllNbtListCommand);
    }

}
