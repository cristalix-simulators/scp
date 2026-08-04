package dev.matswuuu.sprukkit.command.tabcompleter.impl;

import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@TabCompleter
@Component
public class PlayerCompleterHandler {

    /**
     * @param sender Отправитель команды
     * @param args Текущие аргументы в команде
     * @return Список игроков онлайн, чей ник начинается на
     * то, что ввел отправитель
     */
    @CompleterHandler
    public List<String> complete(@Sender CommandSender sender, String[] args) {
        var lastWord = args[args.length - 1];
        var senderPlayer = sender instanceof Player p ? p : null;
        return Bukkit.getOnlinePlayers().stream()
                .filter(p -> (senderPlayer == null || senderPlayer.canSee(p)) &&
                        StringUtil.startsWithIgnoreCase(p.getName(), lastWord))
                .map(HumanEntity::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

}
