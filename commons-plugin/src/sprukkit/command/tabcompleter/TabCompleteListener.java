package dev.matswuuu.sprukkit.command.tabcompleter;

import dev.matswuuu.sprukkit.command.CommandManager;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.server.TabCompleteEvent;
import org.bukkit.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.bukkit.command.SimpleCommandMap.PATTERN_ON_SPACE;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TabCompleteListener  {

    CommandManager commandManager;

    @GenericEventHandler
    public void onTabComplete(TabCompleteEvent event) {
        var cmdLine = event.getBuffer();
        if (!cmdLine.startsWith("/")) return;

        var sender = event.getSender();
        var prefix = sender instanceof Player ? "/" : "";
        var spaceIndex = cmdLine.indexOf(' ');

        List<String> completions;
        if (spaceIndex == -1) {
            completions = commandManager.getAllowedCommands(sender).stream()
                    .map(name -> prefix + name)
                    .filter(name -> StringUtil.startsWithIgnoreCase(name, cmdLine))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        } else {
            var commandName = cmdLine.substring(0, spaceIndex);
            var target = Bukkit.getCommandMap().getCommand(commandName);

            if (target == null) return;

            var argLine = cmdLine.substring(spaceIndex + 1);
            var args = PATTERN_ON_SPACE.split(argLine, -1);
            completions = target.tabComplete(sender, commandName, args);
        }

        event.setCompletions(completions);
    }

}
