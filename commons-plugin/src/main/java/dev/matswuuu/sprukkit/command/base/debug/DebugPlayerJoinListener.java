package dev.matswuuu.sprukkit.command.base.debug;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DebugPlayerJoinListener  {

    DebugManager debugManager;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var console = Bukkit.getConsoleSender();

        if (debugManager.isActive(player.getName()))
            debugManager.addActive(player, player);
        else if (debugManager.isActive(console.getName()))
            debugManager.addActive(console, player);
    }

}

