package dev.matswuuu.sprukkit.realm.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.ServerNameMessage;
import ru.cristalix.core.realm.IRealmService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinServerNameEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    IDisplayService displayService;
    IRealmService realmService;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        var realmInfo = realmService.getCurrentRealmInfo();
        var message = new ServerNameMessage(
                realmInfo.getRealmId(),
                realmInfo.getReadableName(),
                realmInfo.isLobbyServer()
        );
        displayService.sendServerName(playerId, message);
    }

}
