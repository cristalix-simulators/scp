package dev.matswuuu.scp.match;

import dev.matswuuu.scp.database.MongoModule;
import dev.matswuuu.scp.match.packet.SaveMatchDataPackage;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import tools.jackson.databind.ObjectMapper;

@Slf4j
public class MatchService {

    private final ISocketClient socketClient;
    private final MongoModule mongoModule;
    private final ObjectMapper objectMapper;

    public MatchService(ISocketClient socketClient,
                        MongoModule mongoModule,
                        ObjectMapper objectMapper) {
        this.socketClient = socketClient;
        this.mongoModule = mongoModule;
        this.objectMapper = objectMapper;

        socketClient.registerCapabilities(
                Capability.builder()
                        .className(SaveMatchDataPackage.class.getName())
                        .notification(true)
                        .build()
        );
        socketClient.addListener(SaveMatchDataPackage.class, (realmId, packet) -> {
            var matchData = packet.getMatchData();
            try {
                var json = objectMapper.writerFor(matchData.getClass()).writeValueAsString(matchData);
                var document = mongoModule.getC7xDatabase().createDocument().fromJson(json);
                mongoModule.getC7xDatabase()
                        .insert(mongoModule.getMatchCollection(), document)
                        .thenAccept(_ -> log.info("Saved match data '{}' from {}", matchData.getArenaId(), realmId.getRealmName()))
                        .exceptionally(error -> {
                            log.error("Failed to save match data '{}' from {}", matchData.getArenaId(), realmId.getRealmName(), error);
                            return null;
                        });
            } catch (Exception error) {
                log.error("Failed to save match data '{}' from {}", matchData.getArenaId(), realmId.getRealmName(), error);
            }
        });
    }

}
