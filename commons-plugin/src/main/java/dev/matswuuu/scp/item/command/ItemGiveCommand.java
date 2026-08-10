package dev.matswuuu.scp.item.command;

import dev.matswuuu.scp.item.service.ItemService;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.IntegerArgument;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

@Slf4j
public class ItemGiveCommand extends BukkitCommand {

    private final ItemService itemService;
    private final PlayerArgument targetArgument = new PlayerArgument("target");
    private final StringArgument itemNameArgument = new StringArgument("item");
    private final IntegerArgument amountArgument = IntegerArgument.builder().name("amount").min(1).max(64).build();

    public ItemGiveCommand(ItemService itemService) {
        super("give");
        this.itemService = itemService;
        setPermission("scp.item.give");
        setArguments(targetArgument, itemNameArgument, amountArgument);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var sender = execution.getSender().getDelegate();
        var targetPlayer = execution.<PlayerArgumentInfo>getArgumentValue(targetArgument).getPlayer();
        var name = execution.getArgumentValue(itemNameArgument);
        var count = execution.getArgumentValue(amountArgument);
        var itemStack = itemService.getItemStack(name);
        itemStack.setAmount(count);
        targetPlayer.getInventory().addItem(itemStack);
        sender.sendMessage("Gave item %s:%s to %s".formatted(name, count, targetPlayer.getName()));
        log.info("Gave item {}:{} to {}", name, count, targetPlayer.getName());
    }

}
