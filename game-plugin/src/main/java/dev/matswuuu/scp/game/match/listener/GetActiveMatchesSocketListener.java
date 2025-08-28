package dev.matswuuu.scp.game.match.listener;

import dev.matswuuu.scp.game.match.GameMatchService;
import dev.matswuuu.scp.plugin.match.packet.GetActiveMatchesPackage;
import dev.matswuuu.sprukkit.commons.socket.SocketListener;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.network.SocketClient;
import ru.cristalix.core.realm.RealmId;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GetActiveMatchesSocketListener implements SocketListener<GetActiveMatchesPackage> {

    GameMatchService matchService;

    @Override
    public void onReceived(RealmId realmId, GetActiveMatchesPackage packet) {
        var activeMatches = matchService.getActiveMatches();
        packet.setMatches(activeMatches);
    }

}
