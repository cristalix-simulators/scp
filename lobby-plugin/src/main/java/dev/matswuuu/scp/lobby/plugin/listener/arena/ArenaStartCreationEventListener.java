package dev.matswuuu.scp.lobby.plugin.listener.arena;

import dev.matswuuu.scp.lobby.plugin.entity.player.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.service.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.service.role.RoleService;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.util.player.GamePlayerUtil;
import dev.matswuuu.sprukkit.multiarena.event.arena.ArenaStartCreationEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaStartCreationEventListener
        implements BukkitEventListener<ArenaStartCreationEvent> {

    LobbyRoleService roleService;

    @Override
    public void onEvent(ArenaStartCreationEvent event) {
        var arenaProperties = event.getArenaProperties();
        var playerSettings = arenaProperties.getPlayerSettings();

        for (var playerId : event.getPlayers()) {
            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(playerId);
            var role = roleService.getChosenRole(gamePlayer);
            var settings = playerSettings.computeIfAbsent(playerId, _ -> new HashMap<>());
            settings.put("role", role.name());
        }
    }

}
