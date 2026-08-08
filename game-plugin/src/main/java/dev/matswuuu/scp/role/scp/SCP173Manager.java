package dev.matswuuu.scp.role.scp;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.player.PlayerState;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.screendimmer.data.ScreenDimmer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import ru.cristalix.core.event.EventContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP173Manager implements PlayerGameLifecycle {

    private static final String SCP_173 = "scp-173";
    private static final int BLINK_RADIUS = 32;
    private static final int BLINK_PERIOD = 5 * 20;
    private static final Duration BLINK_TIME = Duration.ofSeconds(1);

    private static final double DAMAGE_RADIUS = 0.2;

    Map<UUID, GameSCPArena> players = new HashMap<>();
    DamageService damageService;

    public void blink() {
        for (var playerId : players.keySet()) {
            var scpPlayer = Bukkit.getPlayer(playerId).<SCPSessionPlayer>getBungeePlayer();
            if (!scpPlayer.isAlive()) continue;

            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyPlayers(scpLocation, BLINK_RADIUS, GameUtil::isHumanOr343);

            var screenDimmer = ScreenDimmer.builder()
                    .color(Palette.BLACK)
                    .displayTime(BLINK_TIME.toSeconds())
                    .build();
            Wada.get().getScreenDimmerManager().show(screenDimmer, players);

            for (var p : players) {
                var nearbyPlayer = p.<SCPSessionPlayer>getBungeePlayer();
                var stateMap = nearbyPlayer.getStateMap();
                stateMap.put(PlayerState.SCP_173_BLINKING, System.currentTimeMillis() + BLINK_TIME.toMillis());
            }
        }
    }

    public void damage() {
        for (var playerId : players.keySet()) {
            var scpPlayer = Bukkit.getPlayer(playerId).<SCPSessionPlayer>getBungeePlayer();
            if (!scpPlayer.isAlive()) continue;

            var damage = scpPlayer.getRole().getDamage();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, DAMAGE_RADIUS);

            for (var p : players) {
                damageService.damage(p, scpPlayer, damage);
            }
        }
    }

    public void updateWalkSpeed() {
        for (var e : players.entrySet()) {
            var scpPlayer = Bukkit.getPlayer(e.getKey()).<SCPSessionPlayer>getBungeePlayer();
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
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(BLINK_PERIOD, _ -> blink());
        context.every(10, _ -> damage());
        context.every(10, _ -> updateWalkSpeed());
        context.subscribe(EntityDamageByEntityEvent.class, this::onEntityDamageByEntity);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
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

    private void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player targetPlayer)) return;
        if (!(event.getDamager() instanceof Player damagerPlayer)) return;

        SCPSessionPlayer target = targetPlayer.getBungeePlayer();
        SCPSessionPlayer damager = damagerPlayer.getBungeePlayer();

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
