package dev.matswuuu.scp.map.sterilization;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.configuration.GameConfig;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.util.SprukkitTranslate;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.alert.data.Title;
import gg.cristalix.wada.component.music.data.Music;
import gg.cristalix.wada.component.soundplayer.data.Sound;
import org.bukkit.entity.Player;
import ru.cristalix.core.i18n.I18n;

import java.time.Duration;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class SterilizationService implements GameLifecycle {

    private static final String LIGHT_ZONE = "light";
    private static final long FINAL_COUNTDOWN_MILLIS = TimeUnit.SECONDS.toMillis(10);
    private static final long DAMAGE = 100_000;

    private final ConfigSupplier<GameConfig> gameConfig;
    private final DoorService doorService;
    private final DamageService damageService;
    private final ElevatorService elevatorService;

    public SterilizationService(ConfigSupplier<GameConfig> gameConfig,
                                DoorService doorService,
                                DamageService damageService,
                                ElevatorService elevatorService) {
        this.gameConfig = gameConfig;
        this.doorService = doorService;
        this.damageService = damageService;
        this.elevatorService = elevatorService;
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var notifications = gameConfig.get().getSterilizationNotifications();
        if (notifications.isEmpty()) return;

        var total = notifications.values().stream()
                .mapToLong(Duration::toMillis)
                .max()
                .orElse(0L);
        if (total <= 0) return;

        var sterilizationAt = System.currentTimeMillis() + total;
        var minTimeLeft = notifications.values().stream()
                .min(Comparator.comparingLong(Duration::toMillis))
                .orElse(Duration.ZERO);

        for (Map.Entry<String, Duration> entry : notifications.entrySet()) {
            var delay = Math.max(0, total - entry.getValue().toMillis());
            sendSterilization(arena, delay, TimeUnit.MILLISECONDS, entry.getKey(), entry.getValue());
        }

        arena.getContext().after(ticks(total - minTimeLeft.toMillis()), _ -> {
            if (isCanceled(arena)) return;
            doorService.openAndBan(arena, LIGHT_ZONE);
        });

        arena.getContext().after(ticks(total - FINAL_COUNTDOWN_MILLIS), _ -> startCountdown(arena, sterilizationAt));
    }

    private void startCountdown(GameSCPArena arena, long sterilizationAt) {
        arena.getContext().every(20, task -> {
            if (isCanceled(arena)) {
                task.cancel();
                return;
            }

            var leftSeconds = Math.max(0, (sterilizationAt - System.currentTimeMillis() + 999) / 1000);
            if (leftSeconds == 0) {
                task.cancel();
                sterilize(arena);
                return;
            }

            var players = lightZonePlayers(arena);
            if (players.isEmpty()) return;

            var title = Title.builder()
                    .message(I18n.of(SCPi18n.SCP_GAME_MAP_STERILIZATION_COUNTDOWN,
                            I18n.of(SprukkitTranslate.UTIL_TIME_SECOND, leftSeconds)))
                    .build();
            Wada.get().getAlertManager().sendTitle(title, players);

            for (var observer : arena.getPlayers()) {
                for (var target : players) {
                    GameUtil.glow(observer, target, TimeUnit.SECONDS.toMillis(1));
                }
            }
        });
    }

    private void sterilize(GameSCPArena arena) {
        doorService.ban(arena, LIGHT_ZONE);
        elevatorService.lockElevators(arena, Set.of(LIGHT_ZONE));

        for (var scpPlayer : arena.getPlayers(LIGHT_ZONE)) {
            var player = scpPlayer.getPlayer();
            if (player != null) {
                damageService.damage(player, null, DAMAGE, true);
            }
        }

        arena.getContext().after(10, _ ->
                Wada.get().getAlertManager().sendTitle(Title.builder().message("").build(), arena.getPlayers()));
    }

    private void sendSterilization(GameSCPArena arena, long time, TimeUnit unit,
                                   String soundUrl, Duration timeLeft) {
        arena.getContext().after(unit.toMillis(time) / 50, _ -> {
            if (isCanceled(arena)) return;

            var players = lightZonePlayers(arena);
            if (players.isEmpty()) return;

            Music music = Music.builder()
                    .url(soundUrl)
                    .build();
            Wada.get().getMusicPlayer().play(music, players);

            var title = Title.builder()
                    .message(I18n.of(SCPi18n.SCP_GAME_MAP_STERILIZATION_TIME_LEFT, formatTimeLeft(timeLeft)))
                    .build();
            Wada.get().getAlertManager().sendTitle(title, players);
        });
    }

    private Set<Player> lightZonePlayers(GameSCPArena arena) {
        return arena.getPlayers(LIGHT_ZONE).stream()
                .map(SCPSessionPlayer::getPlayer)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private String formatTimeLeft(Duration timeLeft) {
        if (timeLeft.toMillis() >= TimeUnit.MINUTES.toMillis(1)) {
            return I18n.of(SprukkitTranslate.UTIL_TIME_MINUTE, timeLeft.toMinutes());
        }
        return I18n.of(SprukkitTranslate.UTIL_TIME_SECOND, timeLeft.toSeconds());
    }

    private boolean isCanceled(GameSCPArena arena) {
        return arena.isEnded() || arena.isWarheadDetonated();
    }

    private long ticks(long millis) {
        return Math.max(0, millis / 50);
    }

}