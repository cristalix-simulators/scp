package dev.matswuuu.scp.plugin.item.command.nbt;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = NbtCommand.class,
        value = @Command(
                aliases = "current",
                permissions = NbtCommand.PERMISSION
        )
)
@Component
public class GetNbtTagsCommand {

    @CommandHandler
    public void execute(@Sender Player player) {
        var item = player.getInventory().getItemInMainHand();
        player.sendMessage(NBTUtils.getNbtTag(item).toString());
    }

}
