package dev.matswuuu.scp.game;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.match.GameMatchService;
import dev.matswuuu.scp.match.MatchResult;
import dev.matswuuu.scp.player.StatisticsKey;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.tab.payload.TabUpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.TimeFormatter;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.scp.lifecycle.LifecycleManager;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.endscreen.data.EndScreen;
import gg.cristalix.wada.component.endscreen.data.EndStatus;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.transfer.ITransferService;

import java.util.*;

@Slf4j
public class GameService implements PlayerGameLifecycle {

    private final Set<KeyBinding> keyBindings = new HashSet<>();

    private final GameRoleService roleService;
    private final GameSessionPlayerService playerService;
    private final MessageService messageService;
    private final GameMatchService matchService;
    private final ConfigSupplier<MapConfig> mapConfig;
    private final IDisplayService displayService;
    private LifecycleManager lifecycleManager;

    public GameService(GameRoleService roleService,
                       GameSessionPlayerService playerService,
                       MessageService messageService,
                       GameMatchService matchService,
                       ConfigSupplier<MapConfig> mapConfig,
                       IDisplayService displayService) {
        this.roleService = roleService;
        this.playerService = playerService;
        this.messageService = messageService;
        this.matchService = matchService;
        this.mapConfig = mapConfig;
        this.displayService = displayService;
    }

    public void setLifecycleManager(LifecycleManager lifecycleManager) {
        this.lifecycleManager = lifecycleManager;
    }

    public void addKeyBinding(KeyBinding keyBinding) {
        keyBindings.add(keyBinding);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.subscribe(PlayerDeathEvent.class, _ -> updateState(arena));
        context.subscribe(PlayerDeathEvent.class, EventPriority.MONITOR, this::onPlayerDeathGameMode);
        context.subscribe(PlayerJoinEvent.class, this::onPlayerJoinGameMode);
    }

    private void onPlayerJoinGameMode(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        if (playerProfile.hasProperty("teleportCause") || playerProfile.hasProperty("spectate")) return;

        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setNoDamageTicks(Integer.MAX_VALUE);
        player.setFlySpeed(0);

        var movementInput = MovementInput.builder()
                .allowForward(false)
                .allowBackwards(false)
                .allowLeft(false)
                .allowRight(false)
                .allowJumps(false)
                .allowShift(false)
                .allowSprint(false)
                .build();
        displayService.sendMovementInput(player.getUniqueId(), movementInput);
    }

    private void onPlayerDeathGameMode(PlayerDeathEvent event) {
        var player = event.getEntity();
        player.setGameMode(GameMode.SPECTATOR);
        player.setFlySpeed(0.2F);

        var world = player.getWorld();
        for (var stack : event.getDrops()) {
            if (stack != null && stack.getType() != Material.AIR) {
                world.dropItem(player.getLocation(), stack);
            }
        }
        player.getInventory().clear();

        var movementInput = MovementInput.builder()
                .allowForward(true)
                .allowBackwards(true)
                .allowLeft(true)
                .allowRight(true)
                .allowShift(true)
                .allowJumps(true)
                .allowSprint(true)
                .build();
        displayService.sendMovementInput(player.getUniqueId(), movementInput);

        event.setCancelled(true);
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        updateState(arena);
    }

    public void setLoadingState(GameSCPArena arena, LoadingState loadingState) {
        arena.setLoadingState(loadingState);
        updateLoadingState(arena, arena.getPlayers());
    }

    public void updateLoadingState(GameSCPArena arena, Collection<? extends Player> players) {
        var loadingState = arena.getLoadingState();
        var loadingManager = Wada.get().getLoadingScreenManager();

        if (loadingState == null) {
            loadingManager.remove(players);
        } else {
            var progress = org.apache.commons.lang3.RandomUtils.nextDouble(0.2, 0.8);
            loadingManager.show(players, mapConfig.get().getGame().getLoadingImageUrl());
            loadingManager.updateProgress(loadingState.getLocalizedText(), progress, players);
        }
    }

    public void startGame(GameSCPArena arena) {
        arena.setStatus(ArenaStatus.STARTED);

        var players = arena.<SCPSessionPlayer>getSCPPlayers();
        for (var player : players) {
            roleService.initializePlayerRole(player);
            Wada.get().getKeyBindingManager().add(player.getPlayer(), keyBindings);
            playerService.setNameTags(player, Collections.emptyList());
        }
        roleService.teleportToSpawn(arena, players);
        lifecycleManager.onGameStart(arena);

        updatePlayers(arena, arena.getPlayers());    }

    public void endGame(GameSCPArena arena) {
        arena.setEnded(true);
        arena.getContext().after(10 * 20, _ -> {
            var lobby = arena.getLobbyRealm();
            var players = arena.getPlayersIds();
            if (!players.isEmpty()) {
                ITransferService.get().transferBatch(players, lobby);
            }
        });

        var matchData = matchService.getMatchData(arena);
        matchService.sendMatchData(matchData);
    }

    public void updatePlayers(GameSCPArena arena, Collection<? extends Player> players) {
        var groups = new HashMap<String, Integer>();
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            if (!scpPlayer.isAlive()) continue;
            var group = scpPlayer.getRole().getGroup();
            groups.merge(group, 1, Integer::sum);
        }
        var payload = new TabUpdatePayload(groups);
        messageService.send(players, SCPChannel.UPDATE_TAB, payload);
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
            Wada.get().getEndScreenManager().show(endScreen.build(), player);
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
        var losers = arena.getSCPPlayers().stream()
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
