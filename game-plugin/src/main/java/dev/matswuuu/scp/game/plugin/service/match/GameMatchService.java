package dev.matswuuu.scp.game.plugin.service.match;

import dev.matswuuu.scp.plugin.entity.match.MatchData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.stereotype.Service;
import ru.cristalix.core.multiarena.Arena;
import ru.cristalix.core.multiarena.IBukkitArena;
import ru.cristalix.core.realm.IRealmService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameMatchService {

    Map<UUID, MatchData> currentMatches = new HashMap<>();
    IRealmService realmService;

    public void startMatch(UUID arenaId) {
        var matchData = new MatchData();
        matchData.setRealm(realmService.getCurrentRealmInfo().getRealmId().getRealmName());
        matchData.setStartTime(System.currentTimeMillis());
        currentMatches.put(arenaId, matchData);

//        Arena
    }

}
