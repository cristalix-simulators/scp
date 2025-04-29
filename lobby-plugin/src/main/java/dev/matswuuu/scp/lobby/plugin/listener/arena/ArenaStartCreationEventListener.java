package dev.matswuuu.scp.lobby.plugin.listener.arena;

import dev.matswuuu.scp.lobby.plugin.role.LobbyRoleService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.arena.ArenaStartCreationEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.multiarena.MultiArenaService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaStartCreationEventListener
        implements BukkitEventListener<ArenaStartCreationEvent> {

    LobbyRoleService roleService;

    @Override
    public void onEvent(ArenaStartCreationEvent event) {
//        var arenaProperties = event.getArenaProperties();
//        var playerSettings = arenaProperties.getPlayerSettings();

        for (var playerId : event.getPlayers()) {
//            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(playerId);
//            var role = roleService.getChosenRole(gamePlayer);
//            var settings = playerSettings.computeIfAbsent(playerId, _ -> new HashMap<>());
//            settings.put("role", role.name());
        }
    }

}
