package dev.matswuuu.scp.game.map.listener;

import dev.matswuuu.scp.game.map.GameSCPMapService;
import dev.matswuuu.scp.plugin.map.packet.LoadGameMapPackage;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.commons.socket.SocketListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LoadGameMapSocketListener implements SocketListener<LoadGameMapPackage> {

    GameSCPMapService mapService;

    @Override
    public boolean isNotification() {
        return true;
    }

    @BukkitSync
    @Override
    public void onReceived(RealmId realmId, LoadGameMapPackage packet) {
        var arenaId = packet.getArenaId();
        var worldName = packet.getWorldName();
        var offset = packet.getOffset();
        mapService.loadMap(arenaId, worldName, offset);
    }

}
