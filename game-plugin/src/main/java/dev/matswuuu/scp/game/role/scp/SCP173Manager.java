package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.screendimmer.data.ScreenDimmer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP173Manager implements PlayerGameLifecycle {

    private static final String SCP_173 = "scp-173";
    private static final int BLINK_RADIUS = 32;
    private static final int BLINK_PERIOD = 5;
    private static final Duration BLINK_TIME = Duration.ofSeconds(1);

    private static final double DAMAGE_RADIUS = 0.2;

    Map<UUID, GameSCPArena> players = new HashMap<>();
    DamageService damageService;
    Wada wada;

    @Async
    @Scheduled(fixedRate = BLINK_PERIOD, timeUnit = TimeUnit.SECONDS)
    public void blink() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            if (!scpPlayer.isAlive()) continue;

            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyPlayers(scpLocation, BLINK_RADIUS, GameUtil::isHumanOr343);

            var screenDimmer = ScreenDimmer.builder()
                    .color(Palette.BLACK)
                    .displayTime(BLINK_TIME.toSeconds())
                    .build();
            wada.getScreenDimmerManager().show(screenDimmer, players);

            for (var p : players) {
                var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(p);
                var stateMap = nearbyPlayer.getStateMap();
                stateMap.put(PlayerState.SCP_173_BLINKING, System.currentTimeMillis() + BLINK_TIME.toMillis());
            }
        }
    }

    @Async
    @Scheduled(fixedRate = 100)
    public void damage() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            if (!scpPlayer.isAlive()) continue;

            var damage = scpPlayer.getRole().getDamage();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, DAMAGE_RADIUS);

            for (var p : players) {
                damageService.damage(p, scpPlayer, damage);
            }
        }
    }

    @Async
    @Scheduled(fixedRate = 100)
    public void updateWalkSpeed() {
        for (var e : players.entrySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(e.getKey());
            if (!scpPlayer.isAlive()) continue;

            var player = scpPlayer.getPlayer();
            var arena = e.getValue();
            var seen = GameUtil.getPlayersInCone(arena, player, BLINK_RADIUS).stream()
                    .filter(GameUtil::isHumanOr343)
                    .anyMatch(v -> !v.getStateMap().containsKey(PlayerState.SCP_173_BLINKING));
            scpPlayer.setWalkSpeed(seen ? 0 : scpPlayer.getRole().getWalkSpeed());
        }
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_173)) {
                players.put(scpPlayer.getId(), arena);
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            players.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        players.remove(player.getId());
    }

    @GenericEventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player targetPlayer)) return;
        if (!(event.getDamager() instanceof Player damagerPlayer)) return;

        var target = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(targetPlayer);
        var damager = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(damagerPlayer);

        if (!damager.getRole().getName().equals(SCP_173)) return;

        if (!target.getStateMap().containsKey(PlayerState.SCP_173_BLINKING)) {
            event.setCancelled(true);
            return;
        }

        var arena = players.get(damager.getId());
        var seen = GameUtil.getPlayersInCone(arena, damagerPlayer, BLINK_RADIUS).stream()
                .filter(GameUtil::isHumanOr343)
                .anyMatch(v -> !v.getStateMap().containsKey(PlayerState.SCP_173_BLINKING));
        if (seen) {
            event.setCancelled(true);
        }
    }

}
