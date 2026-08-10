package dev.matswuuu.scp.item.command;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

import java.util.EnumSet;

public class ItemMenuCommand extends BukkitCommand {

    private final ItemSelectMenu itemSelectMenu;

    public ItemMenuCommand(ItemSelectMenu itemSelectMenu) {
        super("menu");
        this.itemSelectMenu = itemSelectMenu;
        setPermission("scp.item.menu");
        setAllowedExecutors(CommandExecutorType.PLAYER);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        itemSelectMenu.open(execution.getSender().getPlayer(), EnumSet.allOf(ItemGroup.class));
    }

}
