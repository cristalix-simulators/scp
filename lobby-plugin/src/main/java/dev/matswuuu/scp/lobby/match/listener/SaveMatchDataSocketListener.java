package dev.matswuuu.scp.lobby.match.listener;

import dev.matswuuu.scp.lobby.match.service.MatchService;
import dev.matswuuu.scp.plugin.match.packet.SaveMatchDataPackage;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

@Component
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SaveMatchDataSocketListener {

    MatchService matchService;
    ISocketClient socketClient;

    @PostConstruct
    public void init() {
        socketClient.registerCapabilities(
                Capability.builder()
                        .className(SaveMatchDataPackage.class.getName())
                        .notification(true)
                        .build()
        );
        socketClient.addListener(SaveMatchDataPackage.class, (realmId, packet) -> {
            var matchData = packet.getMatchData();
            var id = matchService.getNextId();
            matchData.setId(id);
            matchData = matchService.save(matchData);
            log.info("Save match data '{}' from {}", matchData.getId(), realmId.getRealmName());
        });
    }

}
