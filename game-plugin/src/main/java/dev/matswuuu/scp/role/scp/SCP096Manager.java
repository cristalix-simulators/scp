package dev.matswuuu.scp.role.scp;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.CooldownUtils;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.event.EventContext;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP096Manager implements PlayerGameLifecycle {

    private static final String SCP_096 = "scp-096";
    private static final String RAGE_KEY = "scp-096-rage";
    private static final String TARGETS_KEY = "scp-096-targets";
    private static final int RAGE_DISTANCE = 32;
    private static final Duration RAGE_DURATION = Duration.ofSeconds(20);
    private static final Duration RAGE_COOLDOWN = Duration.ofSeconds(20);
    private static final float RAGE_SPEED = 0.4F;

    Map<SCPSessionPlayer, GameSCPArena> players = new HashMap<>();
    Plugin plugin;

    public void checkPlayersInCone() {
        for (var e : players.entrySet()) {
            var scpPlayer = e.getKey();
            if (!scpPlayer.isAlive()) continue;

            var player = scpPlayer.getPlayer();
            var arena = e.getValue();
            GameUtil.getPlayersInCone(arena, player, RAGE_DISTANCE).stream()
                    .filter(GameUtil::isHumanOr343)
                    .filter(v -> !v.getStateMap().containsKey(PlayerState.SCP_173_BLINKING))
                    .findFirst()
                    .ifPresent(target -> tryRage(scpPlayer, target));
        }
    }

    private void rage(SCPSessionPlayer scp096, SCPPlayer target) {
        var scpPlayer = scp096.getPlayer();
        var targetPlayer = target.getPlayer();

        var targets = NBTUtils.getIntArray(scpPlayer, TARGETS_KEY);
        targets = ArrayUtils.add(targets, targetPlayer.getEntityId());
        NBTUtils.setIntArray(scpPlayer, TARGETS_KEY, targets);

        var rageStart = NBTUtils.getLong(scpPlayer, RAGE_KEY);
        var passed = System.currentTimeMillis() - rageStart;
        GameUtil.glow(scpPlayer, targetPlayer, RAGE_DURATION.toMillis() - passed);
    }

    private void tryRage(SCPSessionPlayer scp096, SCPPlayer target) {
        var scpPlayer = scp096.getPlayer();

        var isRaged = NBTUtils.hasKey(scpPlayer, RAGE_KEY);
        if (isRaged) {
            rage(scp096, target);
        } else {
            CooldownUtils.execute(scp096.getPlayer().getName(), "scp096-rage", () -> {
                rage(scp096, target);

                NBTUtils.setLong(scpPlayer, RAGE_KEY, System.currentTimeMillis());

                scp096.setWalkSpeed(0);
                Bukkit.getScheduler().runTaskLater(plugin, () -> scp096.setWalkSpeed(RAGE_SPEED), 3 * 20); // 3 - Animation duration
                Bukkit.getScheduler().runTaskLater(plugin, () -> calmDown(scp096), RAGE_DURATION.toSeconds() * 20);
            }, RAGE_DURATION.toMillis() + RAGE_COOLDOWN.toMillis(), TimeUnit.MILLISECONDS);
        }
    }

    private void calmDown(SCPSessionPlayer scp096) {
        var scpPlayer = scp096.getPlayer();
        if (scpPlayer == null) return; // If player left game
        scp096.setWalkSpeed(scp096.getRole().getWalkSpeed());
        NBTUtils.removeKey(scpPlayer, RAGE_KEY);
        NBTUtils.removeKey(scpPlayer, TARGETS_KEY);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.subscribe(PlayerShootEntityEvent.class, this::onPlayerShootEntity);
        context.subscribe(EntityDamageByEntityEvent.class, EventPriority.LOWEST, this::onEntityDamageByEntity);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_096)) {
                players.put(scpPlayer, arena);
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            players.remove(scpPlayer);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        players.remove(player);
    }

    private void onPlayerShootEntity(PlayerShootEntityEvent event) {
        var targetEntity = event.getTarget();
        if (!(targetEntity instanceof Player player)) return;

        SCPSessionPlayer target = player.getBungeePlayer();
        if (!players.containsKey(target)) return;

        var shooter = event.getGamePlayer();

        var shooterPlayer = shooter.getPlayer();
        var targetPlayer = target.getPlayer();
        var distance = targetPlayer.getLocation().distanceSquared(shooterPlayer.getLocation());
        if (distance > RAGE_DISTANCE * RAGE_DISTANCE) return;

        tryRage(target, shooter);
    }

    private void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        SCPSessionPlayer damager = player.getBungeePlayer();
        if (!players.containsKey(damager)) return;

        var targetId = event.getEntity().getEntityId();
        var targets = NBTUtils.getIntArray(player, TARGETS_KEY);
        var cancelled = !ArrayUtils.contains(targets, targetId);
        if (cancelled) event.setCancelled(true);
    }

}
