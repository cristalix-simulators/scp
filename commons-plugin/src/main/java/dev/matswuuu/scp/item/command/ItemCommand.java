package dev.matswuuu.scp.item.command;

import ru.cristalix.core.commander.BukkitCommand;

public class ItemCommand extends BukkitCommand {

    public ItemCommand(ItemGiveCommand itemGiveCommand,
                       ItemMenuCommand itemMenuCommand,
                       ItemListCommand itemListCommand) {
        super("item");
        addSubCommand(itemGiveCommand);
        addSubCommand(itemMenuCommand);
        addSubCommand(itemListCommand);
    }

}
