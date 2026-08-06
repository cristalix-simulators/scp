package dev.matswuuu.sprukkit.util;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import ru.cristalix.core.commander.sender.BukkitCommandSender;
import ru.cristalix.core.commander.sender.ICommandSender;

import java.util.List;

@UtilityClass
public class SprukkitTabCompleters {

    public List<String> onlinePlayers(ICommandSender sender, String prefix) {
        var senderPlayer = sender instanceof BukkitCommandSender b && b.getDelegate() instanceof Player p ? p : null;
        return Bukkit.getOnlinePlayers().stream()
                .filter(p -> (senderPlayer == null || senderPlayer.canSee(p)) &&
                        StringUtil.startsWithIgnoreCase(p.getName(), prefix))
                .map(HumanEntity::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

}
