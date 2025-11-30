package dev.matswuuu.scp.lobby.match.listener;

import dev.matswuuu.scp.lobby.match.MatchService;
import dev.matswuuu.scp.plugin.match.packet.SaveMatchDataPackage;
import dev.matswuuu.sprukkit.commons.socket.SocketListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;

@Component
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SaveMatchDataSocketListener implements SocketListener<SaveMatchDataPackage> {

    MatchService matchService;

    @Override
    public boolean isNotification() {
        return true;
    }

    @Override
    public void onReceived(RealmId realmId, SaveMatchDataPackage packet) {
        var matchData = packet.getMatchData();
        matchService.getNextId()
                .flatMap(id -> {
                    matchData.setId(id);
                    return matchService.save(matchData);
                })
                .subscribe(_ -> log.info("Save match data '{}' from {}", matchData.getId(), realmId.getRealmName()));
    }

}
