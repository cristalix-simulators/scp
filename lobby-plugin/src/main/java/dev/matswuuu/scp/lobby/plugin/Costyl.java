package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.permission.SprukkitPermissionService;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.core.tab.TabService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class Costyl {

    public static final Map<UUID, SCPGamePlayer> players = new HashMap<>();

    @GenericEventHandler
    public void onEvent(PlayerJoinEvent event) {
        var id = event.getPlayer().getUniqueId();
        players.put(id, new SCPGamePlayer(id));
    }

    @GenericEventHandler
    public void onEvent(PlayerQuitEvent event) {
        var id = event.getPlayer().getUniqueId();
        players.remove(id);
    }

}
