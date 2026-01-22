package dev.matswuuu.scp.plugin.item.command;

import com.google.common.collect.HashMultimap;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.*;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Collection;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "list"
//                ,
//                permissions = "admin"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemListCommand {

    ItemService itemService;

    private Collection<Collection<ItemDefinition>> getSortedItems() {
        var definitions = itemService.getItemDefinitions().values();

        var map = HashMultimap.<Class<?>, ItemDefinition>create();
        for (var definition : definitions) {
            map.put(definition.getClass(), definition);
        }

        return map.asMap().values();
    }

    @CommandHandler
    public void execute(@Sender Player player) {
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
