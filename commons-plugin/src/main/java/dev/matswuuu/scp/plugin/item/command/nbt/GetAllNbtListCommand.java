package dev.matswuuu.scp.plugin.item.command.nbt;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = NbtCommand.class,
        value = @Command(
                aliases = "all",
                permissions = NbtCommand.PERMISSION
        )
)
@Component
public class GetAllNbtListCommand {

    @CommandHandler
    public void execute(@Sender CommandSender sender) {
        sender.sendMessage(String.join(", ", SCPNBT.getTags()));
    }

}
