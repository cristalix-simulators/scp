package dev.matswuuu.sprukkit.realm;

import dev.matswuuu.sprukkit.commons.realm.SprukkitRealmService;
import org.bukkit.Bukkit;
import org.springframework.context.annotation.DependsOn;
import ru.cristalix.core.EventBus;
import ru.cristalix.core.internal.BukkitInternals;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.scoreboard.IScoreboardService;
import ru.cristalix.core.scoreboard.SimpleBoardObjective;
import ru.cristalix.core.util.UtilLegacy;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@DependsOn("bukkitInternals")
//@Service
public class SprukkitBukkitRealmService extends SprukkitRealmService {

    public SprukkitBukkitRealmService(EventBus<?> eventBus,
                                      ISocketClient socketClient,
                                      RealmInfo realmInfo) {
        super(eventBus, socketClient, realmInfo);
    }

    private List<String> getRealmScoreboardLines(SimpleBoardObjective simpleBoardObjective) {
        return simpleBoardObjective.getObjective().getScores().object2IntEntrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("deprecation")
    @Override
    public RealmInfo getCurrentRealmInfo() {
        var realmInfo = super.getCurrentRealmInfo();
        realmInfo.setCurrentPlayers(Bukkit.getOnlinePlayers().size());

        var maxPlayers = realmInfo.getMaxPlayers() +
                UtilLegacy.fallbackExtraSlots(realmInfo, realmInfo.getExtraSlots());
        BukkitInternals.internals().setMaxPlayers(maxPlayers);

        var service = IScoreboardService.get();
        if (service != null) {
            var board = service.getServerStatusBoard();
            realmInfo.setReadableName(board.getDisplayName());
            realmInfo.setRealmScoreboard(getRealmScoreboardLines(board));
        }

        return realmInfo;
    }

}
