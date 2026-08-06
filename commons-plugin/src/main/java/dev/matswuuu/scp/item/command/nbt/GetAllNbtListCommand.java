package dev.matswuuu.scp.item.command.nbt;

import dev.matswuuu.scp.item.SCPNBT;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class GetAllNbtListCommand extends BukkitCommand {

    public GetAllNbtListCommand() {
        super("all");
        setPermission(NbtCommand.PERMISSION);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        execution.getSender().getDelegate().sendMessage(String.join(", ", SCPNBT.getTags()));
    }

}
