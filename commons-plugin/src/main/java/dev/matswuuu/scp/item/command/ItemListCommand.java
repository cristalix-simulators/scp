package dev.matswuuu.scp.item.command;

import com.google.common.collect.HashMultimap;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.NBTUtils;
import net.md_5.bungee.api.chat.*;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

import java.util.Collection;

public class ItemListCommand extends BukkitCommand {

    private final ItemService itemService;

    public ItemListCommand(ItemService itemService) {
        super("list");
        this.itemService = itemService;
        setPermission("scp.item.list");
        setAllowedExecutors(CommandExecutorType.PLAYER);
    }

    private Collection<Collection<ItemDefinition>> getSortedItems() {
        var definitions = itemService.getItemDefinitions().values();

        var map = HashMultimap.<Class<?>, ItemDefinition>create();
        for (var definition : definitions) {
            map.put(definition.getClass(), definition);
        }

        return map.asMap().values();
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var player = execution.getSender().getPlayer();
        var builder = new ComponentBuilder(new TextComponent());
        var playerName = player.getName();

        for (var definitions : getSortedItems()) {
            for (var definition : definitions) {
                var itemName = definition.getName();
                var itemStack = itemService.getItemStack(itemName);
                var itemComponent = new ComponentBuilder(new TextComponent(" §7[§r%s§7]§r ".formatted(itemName)))
                        .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/item give %s %s 1".formatted(playerName, itemName)))
                        .event(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new BaseComponent[]{
                                new TextComponent("{\"id\":\"" + itemStack.getType().id + "\",\"Count\":" + itemStack.getAmount() + ",\"tag\":" + NBTUtils.getNbtTag(itemStack).toString() + "}")
                        }))
                        .create();

                builder.append(itemComponent);
            }

            builder.append("\n");
        }

        player.sendMessage(builder.create());
    }

}
