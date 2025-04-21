package dev.matswuuu.scp.plugin.item.command.nbt;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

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
        sender.sendMessage(String.join(", ", ItemNBT.getTags()));
    }

}
