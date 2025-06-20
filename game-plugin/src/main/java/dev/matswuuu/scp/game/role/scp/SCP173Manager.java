package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MobEffect;
import net.minecraft.server.v1_12_R1.MobEffectList;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEffect;
import org.bukkit.GameMode;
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
    private static final int BLINK_PERIOD = 6;
    private static final int BLINK_TIME = 2;

    private static final double DAMAGE_RADIUS = 0.2;

    Map<UUID, SCPArena> players = new HashMap<>();
    DamageService damageService;
    Wada wada;

    @Async
    @Scheduled(fixedRate = BLINK_PERIOD, timeUnit = TimeUnit.SECONDS)
    public void blink() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            var player = scpPlayer.getPlayer();
            if (player.getGameMode() == GameMode.SPECTATOR) continue;

            var scpLocation = player.getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, BLINK_RADIUS);
            wada.getChunkUpdateScreenDimmer().sendScreenDimmer(players, Color.BLACK, BLINK_TIME);

            for (var p : players) {
                var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(p);
                var stateMap = nearbyPlayer.getStateMap();
                stateMap.put(PlayerState.BLINKING, System.currentTimeMillis() + BLINK_TIME * 1_000);
            }
        }
    }

    @Async
    @Scheduled(fixedRate = 100)
    public void damage() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            var player = scpPlayer.getPlayer();
            if (player.getGameMode() == GameMode.SPECTATOR) continue;

            var damage = scpPlayer.getRole().getDamage();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, DAMAGE_RADIUS);
            for (var p : players) {
                var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
                var stateMap = nearbyPlayer.getStateMap();
                if (!stateMap.containsKey(PlayerState.BLINKING)) {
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
            var player = scpPlayer.getPlayer();
            if (player.getGameMode() == GameMode.SPECTATOR) continue;

            var arena = e.getValue();
            var seen = GameUtil.getPlayersInCone(arena, player, 60, BLINK_RADIUS).stream()
                    .filter(GameUtil::isHuman)
                    .filter(v -> !v.getStateMap().containsKey(PlayerState.BLINKING))
                    .anyMatch(v -> v.getPlayer().getGameMode() != GameMode.SPECTATOR);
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
