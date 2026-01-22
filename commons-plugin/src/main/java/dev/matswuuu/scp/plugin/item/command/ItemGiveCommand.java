package dev.matswuuu.scp.plugin.item.command;

import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "give"
//                ,
//                permissions = "admin"
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemGiveCommand {

    ItemService itemService;

    @CommandHandler
    public void execute(@Sender CommandSender sender, Player target,
                        String itemName,
                        @Range(min = 1, max = 64) int amount) {
        var itemStack = itemService.getItemStack(itemName);
        itemStack.setAmount(amount);
        target.getInventory().addItem(itemStack);
        sender.sendMessage("Gave item %s:%s to %s".formatted(itemName, amount, target.getName()));
        log.info("Gave item {}:{} to {}", itemName, amount, target.getName());
    }

}
