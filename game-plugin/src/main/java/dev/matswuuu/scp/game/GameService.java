package dev.matswuuu.scp.game;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.configuration.GameProperties;
import dev.matswuuu.scp.game.event.GameEndEvent;
import dev.matswuuu.scp.game.event.GameStartEvent;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.scp.match.GameMatchService;
import dev.matswuuu.scp.plugin.match.MatchResult;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.plugin.util.CollectionUtils;
import dev.matswuuu.scp.tab.payload.TabUpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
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
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.multiarena.ArenaStatus;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

@EnableConfigurationProperties(GameProperties.class)
@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameService {

    GameRoleService roleService;
    GameSessionPlayerService playerService;
    MessageService messageService;
    GameMatchService matchService;
    BindService bindService;
    SprukkitArenaController<SprukkitArena> arenaController;
    Wada wada;
    GameProperties gameProperties;

    public void setLoadingState(GameSCPArena arena, LoadingState loadingState) {
        arena.setLoadingState(loadingState);
        updateLoadingState(arena, arena.getPlayers());
    }

    public void updateLoadingState(GameSCPArena arena, Collection<? extends Player> players) {
        var loadingState = arena.getLoadingState();
        var loadingManager = wada.getLoadingScreenManager();

        if (loadingState == null) {
            loadingManager.remove(players);
        } else {
            var progress = RandomUtils.nextDouble(0.2, 0.8);
            loadingManager.show(players, gameProperties.getLoadingImageUrl());
            loadingManager.updateProgress(loadingState.getLocalizedText(), progress, players);
        }
    }

    public void teleportToSpawn(GameMap gameMap, SCPSessionPlayer scpPlayer) {
        var locationMap = gameMap.getSpawnLocations();
        var roleName = scpPlayer.getRole().getSubgroup();
        var locations = locationMap.get(roleName);
        if (locations.isEmpty()) {
            log.warn("No spawn locations found for role {}", roleName);
            return;
        }

        var location = CollectionUtils.getRandomElement(locations);
        scpPlayer.getPlayer().teleport(location);
    }

    public void teleportToSpawn(SCPSessionPlayer scpPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        Assert.notNull(arena, "Arena not found");
        teleportToSpawn(arena.getGameMap(), scpPlayer);
    }

    public void teleportToSpawn(GameMap gameMap, Collection<SCPSessionPlayer> players) {
        for (var scpPlayer : players) {
            teleportToSpawn(gameMap, scpPlayer);
        }
    }

    public void startGame(GameSCPArena arena) {
        arena.setStatus(ArenaStatus.STARTED);

        var players = arena.<SCPSessionPlayer>getArenaPlayers();
        for (var player : players) {
            roleService.initializePlayerRole(player);
            bindService.sendBinds(player);
            playerService.setNameTags(player, Collections.emptyList());
        }
        teleportToSpawn(arena.getGameMap(), players);

        new GameStartEvent(arena).callEvent();
        updatePlayers(arena, arena.getPlayers());
    }

    public void endGame(GameSCPArena arena) {
        arena.setEnded(true);
        new GameEndEvent(arena).callEvent();
        arenaController.scheduleCloseArena(arena, 10 * 20);

        var matchData = matchService.getMatchData(arena);
        matchService.sendMatchData(matchData);
    }

    public void updatePlayers(GameSCPArena arena, Collection<? extends Player> players) {
        var groups = new HashMap<String, Integer>();
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            if (!scpPlayer.isAlive()) continue;
            var group = scpPlayer.getRole().getGroup();
            groups.merge(group, 1, Integer::sum);
        }
        var payload = new TabUpdatePayload(groups);
        messageService.send(players, SCPChannel.UPDATE_TAB, payload, JsonMessageSerializer.class);
    }

    public void removePlayer(GameSCPArena arena,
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

    public void updateState(GameSCPArena arena) {
        if (arena.getStatus() != ArenaStatus.STARTED) return;
        updatePlayers(arena, arena.getPlayers());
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
