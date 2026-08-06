package dev.matswuuu.scp.match;

import dev.matswuuu.scp.match.packet.SaveMatchDataPackage;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

@Slf4j
public class MatchService {

    public MatchService(ISocketClient socketClient) {
        socketClient.registerCapabilities(
                Capability.builder()
                        .className(SaveMatchDataPackage.class.getName())
                        .notification(true)
                        .build()
        );
        socketClient.addListener(SaveMatchDataPackage.class, (realmId, packet) -> {
            var matchData = packet.getMatchData();
//            matchService.getNextId()
//                    .flatMap(id -> {
//                        matchData.setId(id);
//                        return matchService.save(matchData);
//                    })
//                    .subscribe(_ -> log.info("Save match data '{}' from {}", matchData.getId(), realmId.getRealmName()));
        });
    }


//    Map<UUID, MatchData> matchMap = new HashMap<>();
//    GamePlayerService gamePlayerService;
//    LobbyPlayerService playerService;
//    MatchRepository matchRepository;
//    ISocketClient socketClient;
//
//    private void updatePlayerData(SCPGamePlayer gamePlayer,
//                                  long matchId,
//                                  MatchPlayerData playerData) {
//        gamePlayer.getMatches().add(matchId);
//        var result = playerData.result();
//
//        for (var e : playerData.statistics().entrySet()) {
//            playerService.addStatistics(gamePlayer, e.getKey(), e.getValue());
//        }
//
//        playerService.addStatistics(gamePlayer, StatisticsKey.GAMES, 1L);
//        switch (result) {
//            case WIN, DRAW -> playerService.addStatistics(gamePlayer, StatisticsKey.WINS, 1L);
//            case LOSE, QUIT -> playerService.addStatistics(gamePlayer, StatisticsKey.LOSES, 1L);
//        }
//
//        var roleDataMap = gamePlayer.getRoleDataMap();
//        for (var role : playerData.roles()) {
//            var roleData = roleDataMap.computeIfAbsent(role, _ -> new RoleData());
//            roleData.setLastMatchId(matchId);
//            roleData.getGames().merge(result, 1, Integer::sum);
//        }
//    }
//
//    @CollectionCacheable(cacheNames = "matches")
//    public Flux<MatchData> getMatchesById(Iterable<Long> ids) {
//        return matchRepository.findAllById(ids);
//    }
//
//    @CachePut(cacheNames = "matches", key = "#matchData.id")
//    public Mono<MatchData> save(MatchData matchData) {
//        var matchId = matchData.getId();
//        return Flux.fromIterable(matchData.getPlayers().values())
//                .flatMap(playerData ->
//                        gamePlayerService
//                                .<SCPGamePlayer>updatePlayer(playerData.id(),
//                                        gamePlayer -> updatePlayerData(gamePlayer, matchId, playerData))
//                )
//                .then(matchRepository.save(matchData));
//    }
//
//    public Mono<Long> getNextId() {
//        return matchRepository.count();
//    }
//
//    public MatchData getMatch(UUID arenaId) {
//        return matchMap.get(arenaId);
//    }
//
//    public CompletableFuture<Set<MatchData>> getActiveMatches() {
//        return socketClient.<GetActiveMatchesPackage>writeAndAwaitResponse(new GetActiveMatchesPackage())
//                .thenApply(response -> {
//                    var matches = response.getMatches();
//                    matchMap.clear();
//                    for (var match : matches) {
//                        matchMap.put(match.getArenaId(), match);
//                    }
//                    return matches;
//                })
//                .exceptionally(e -> {
//                    log.error("Could not get active matches", e);
//                    return null;
//                });
//    }

}
