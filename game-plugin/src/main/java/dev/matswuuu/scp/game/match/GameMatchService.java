package dev.matswuuu.scp.game.match;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.match.MatchData;
import dev.matswuuu.scp.plugin.match.MatchPlayerData;
import dev.matswuuu.scp.plugin.match.packet.SaveMatchDataPackage;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameMatchService {

    IRealmService realmService;
    ISocketClient socketClient;
    SprukkitArenaController<SprukkitArena> arenaController;

    @Value("${scp.version}")
    String version;

    public MatchData getMatchData(SCPArena arena) {
        var current = System.currentTimeMillis();
        var players = arena.getAllPlayerMap().values().stream()
                .map(v -> (SCPSessionPlayer) v)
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
                .map(a -> (SCPArena) a)
                .map(this::getMatchData)
                .collect(Collectors.toSet());
    }

}
