package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP173Manager implements GameLifecycle {

    private static final String SCP_173 = "scp-173";
    private static final int BLINK_RADIUS = 32;
    private static final int BLINK_PERIOD = 4;
    private static final int BLINK_TIME = 1;

    private static final double DAMAGE_RADIUS = 0.2;

    Map<UUID, SCPArena> players = new HashMap<>();
    DamageService damageService;
    Wada wada;

    @Async
    @Scheduled(fixedRate = BLINK_PERIOD, timeUnit = TimeUnit.SECONDS)
    public void blink() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            if (!scpPlayer.isAlive()) continue;

            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, BLINK_RADIUS);
            wada.getChunkUpdateScreenDimmer().sendScreenDimmer(players, Color.BLACK, BLINK_TIME);

            for (var p : players) {
                var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(p);
                var stateMap = nearbyPlayer.getStateMap();
                stateMap.put(PlayerState.SCP_173_BLINKING, System.currentTimeMillis() + BLINK_TIME * 1_000);
            }
        }
    }

    @Async
    @Scheduled(fixedRate = 100)
    public void damage() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            if (!scpPlayer.isAlive()) continue;

            var player = scpPlayer.getPlayer();
            var damage = scpPlayer.getRole().getDamage();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, DAMAGE_RADIUS);

            // todo: use bb here

            for (var p : players) {
                var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
                var stateMap = nearbyPlayer.getStateMap();
                if (!stateMap.containsKey(PlayerState.SCP_173_BLINKING)) {
                    damageService.damage(p, scpPlayer, damage);
                }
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
                    .filter(v -> (v.getRole().getName().equals("scp-343") || GameUtil.isHuman(v)) && v.isAlive())
                    .anyMatch(v -> !v.getStateMap().containsKey(PlayerState.SCP_173_BLINKING));
            player.setWalkSpeed(seen ? 0 : scpPlayer.getRole().getWalkSpeed());
        }
    }

    @Override
    public void initialize(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_173)) {
                players.put(scpPlayer.getId(), arena);
            }
        }
    }

    @Override
    public void stop(SCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            players.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        players.remove(player.getId());
    }

}
