package dev.matswuuu.scp.plugin.item.command.nbt;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.util.NBTUtils;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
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
        var nbt = NBTUtils.getNbtTag(item);

        var builder = new ComponentBuilder(new TextComponent("\n"));
        for (var e : nbt.map.entrySet()) {
            builder.append("§5%s §7->§r §o%s§r\n".formatted(e.getKey(), e.getValue()));
        }
        player.sendMessage(builder.create());
    }

}
