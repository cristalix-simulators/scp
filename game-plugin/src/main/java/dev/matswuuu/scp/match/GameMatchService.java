package dev.matswuuu.scp.match;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.match.packet.GetActiveMatchesPackage;
import dev.matswuuu.scp.match.packet.SaveMatchDataPackage;
import dev.matswuuu.scp.util.GameUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;

import java.util.Set;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameMatchService {

    IRealmService realmService;
    ISocketClient socketClient;
    IArenaController<IArena> arenaController;
    String version;

    public GameMatchService(IRealmService realmService,
                            ISocketClient socketClient,
                            IArenaController<IArena> arenaController,
                            String version) {
        this.realmService = realmService;
        this.socketClient = socketClient;
        this.arenaController = arenaController;
        this.version = version;

        socketClient.registerCapabilities(
                Capability.builder()
                        .className(GetActiveMatchesPackage.class.getName())
                        .build()
        );
        socketClient.addListener(GetActiveMatchesPackage.class, (realmId, packet) ->
                packet.setMatches(getActiveMatches()));
    }

    public MatchData getMatchData(GameSCPArena arena) {
        var current = System.currentTimeMillis();
        var players = GameUtil.getAllPlayers(arena).stream()
                .map(v -> new MatchPlayerData(v.getId(), v.getAllRoles(), v.getStatisticsMap(), v.getResult()))
                .collect(Collectors.toMap(MatchPlayerData::id, v -> v));

        MatchData.WarheadState warheadState;
        if (!arena.isActivatedWarhead()) warheadState = MatchData.WarheadState.DISABLED;
        else if (current > arena.getWarheadDetonation()) warheadState = MatchData.WarheadState.DETONATED;
        else warheadState = MatchData.WarheadState.ACTIVATED;

        return MatchData.builder()
                .arenaId(arena.getData().getId())
                .realm(realmService.getCurrentRealmInfo().getRealmId().getRealmName())
                .version(version)
                .mapData(arena.getGameMap().getData())
                .players(players)
                .warheadState(warheadState)
                .startTime(arena.getInitializationTime())
                .endTime(current)
                .build();
    }

    public void sendMatchData(MatchData matchData) {
        socketClient.write(new SaveMatchDataPackage(matchData));
    }

    public Set<MatchData> getActiveMatches() {
        return arenaController.getActiveArenas().stream()
                .map(a -> (GameSCPArena) a)
                .map(this::getMatchData)
                .collect(Collectors.toSet());
    }

}
