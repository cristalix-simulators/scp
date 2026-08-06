package dev.matswuuu.scp.item.command.nbt;

import dev.matswuuu.scp.util.NBTUtils;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

public class GetNbtTagsCommand extends BukkitCommand {

    public GetNbtTagsCommand() {
        super("current");
        setPermission(NbtCommand.PERMISSION);
        setAllowedExecutors(CommandExecutorType.PLAYER);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var player = execution.getSender().getPlayer();
        var item = player.getInventory().getItemInMainHand();
        var nbt = NBTUtils.getNbtTag(item);

        var builder = new ComponentBuilder(new TextComponent("\n"));
        for (var e : nbt.map.entrySet()) {
            builder.append("§5%s §7->§r §o%s§r\n".formatted(e.getKey(), e.getValue()));
        }
        player.sendMessage(builder.create());
    }

}
