package dev.matswuuu.scp.game.game;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.HashMultimap;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.event.GameEndEvent;
import dev.matswuuu.scp.game.game.event.GameStartEvent;
import dev.matswuuu.scp.game.map.configuration.structure.GameMap;
import dev.matswuuu.scp.game.match.GameMatchService;
import dev.matswuuu.scp.game.role.reborn.RebornService;
import dev.matswuuu.scp.plugin.match.MatchData;
import dev.matswuuu.scp.plugin.match.MatchResult;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.utils.collection.CollectionUtils;
import dev.matswuuu.scp.tab.payload.TabUpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.endscreen.data.EndScreen;
import gg.cristalix.wada.component.endscreen.data.EndStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmService;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
 @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameService {

    GameRoleService roleService;
    MessageService messageService;
    GameMatchService matchService;
    SprukkitArenaController<SprukkitArena> arenaController;
    Wada wada;

    public void teleportToSpawn(GameMap gameMap, Collection<SCPSessionPlayer> players) {
        var locationMap = gameMap.getSpawnLocations();
        for (var scpPlayer : players) {
            var roleName = scpPlayer.getRole().getSubgroup();
            var locations = locationMap.get(roleName);
            Assert.notEmpty(locations, "no locations for %s".formatted(roleName));

            var location = CollectionUtils.getRandomElement(locations);
            scpPlayer.getPlayer().teleport(location);
        }
    }

    public void startGame(SCPArena arena) {
        arena.setStatus(ArenaStatus.STARTED);

        var players = arena.<SCPSessionPlayer>getArenaPlayers();
        roleService.initializeRoles(players);

        teleportToSpawn(arena.getGameMap(), players);

        new GameStartEvent(arena).callEvent();
        updatePlayers(arena);
    }

    public void endGame(SCPArena arena) {
        arena.setEnded(true);
        new GameEndEvent(arena).callEvent();
        arenaController.scheduleCloseArena(arena, 10 * 20);

        var matchData = matchService.getMatchData(arena);
        matchService.sendMatchData(matchData);
    }

    private void updatePlayers(SCPArena arena) {
        var groups = new HashMap<String, Integer>();
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            if (!scpPlayer.isAlive()) continue;
            var group = scpPlayer.getRole().getGroup();
            groups.merge(group, 1, Integer::sum);
        }
        var payload = new TabUpdatePayload(groups);
        messageService.send(arena.getPlayers(), SCPChannel.UPDATE_TAB, payload, JsonMessageSerializer.class);
    }

    public void removePlayer(SCPArena arena,
                             SCPSessionPlayer scpPlayer,
                             MatchResult result,
                             String winnerGroup) {
        scpPlayer.setResult(result);

        var statisticMap = scpPlayer.getStatisticsMap();
        var formatted = new LinkedHashMap<String, String>();
        for (var e : statisticMap.entrySet()) {
            var localizedName = e.getKey().getLocalizedName();
            var value = String.valueOf(e.getValue());
            formatted.put(localizedName, value);
        }

        var playtime = System.currentTimeMillis() - arena.getInitializationTime();
        statisticMap.put(StatisticsKey.PLAYTIME, playtime);
        var formattedTime = TimeFormatter.ofMilliseconds(playtime)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .get();
        formatted.put(StatisticsKey.PLAYTIME.getLocalizedName(), formattedTime);

        var status = switch (result) {
            case WIN -> EndStatus.WIN;
            case LOSE, QUIT -> EndStatus.LOSE;
            case DRAW -> EndStatus.NEUTRAL;
        };

        var endScreen = EndScreen.builder()
                .endStatus(status)
                .stats(formatted);
        if (winnerGroup != null) {
            endScreen.dependencyInfo(I18nPattern.GAME_END_SCREEN.formatted(winnerGroup));
        }

        var player = scpPlayer.getPlayer();
        if (player != null) {
            wada.getEndScreenManager().show(endScreen.build(), player);
        }
    }

    public void updateState(SCPArena arena) {
        if (arena.getStatus() != ArenaStatus.STARTED) return;
        updatePlayers(arena);
        if (arena.isEnded()) return;

        var alive = GameUtil.getAlive(arena);
        // Only 1 group is alive == winner
        // 0 is possible in test games, where only 1 player joined
        if (alive.keySet().size() != 1) return;

        var winners = alive.values();
        var losers = arena.getAllPlayerMap().values().stream()
                .map(v -> (SCPSessionPlayer) v)
                .filter(v -> !winners.contains(v))
                .toList();
        var winnerGroup = winners.iterator().next().getRole().getGroup();

        for (var winner : winners) {
            removePlayer(arena, winner, MatchResult.WIN, winnerGroup);
        }
        for (var loser : losers) {
            removePlayer(arena, loser, MatchResult.LOSE, winnerGroup);
        }

        endGame(arena);
    }

}
