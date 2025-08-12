package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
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

    Map<SCPSessionPlayer, SCPArena> players = new HashMap<>();
    CooldownService cooldownService;
    SchedulerService schedulerService;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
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
            cooldownService.execute(scp096, "scp096-rage", () -> {
                rage(scp096, target);

                NBTUtils.setLong(scpPlayer, RAGE_KEY, System.currentTimeMillis());

                scpPlayer.setWalkSpeed(0);
                schedulerService.runTaskLater(() -> scpPlayer.setWalkSpeed(RAGE_SPEED), 3 * 20); // 3 - Animation duration
                schedulerService.runTaskLater(() -> calmDown(scp096), RAGE_DURATION.toSeconds() * 20);
            }, RAGE_DURATION.toMillis() + RAGE_COOLDOWN.toMillis(), TimeUnit.MILLISECONDS);
        }
    }

    private void calmDown(SCPSessionPlayer scp096) {
        var scpPlayer = scp096.getPlayer();
        if (scpPlayer == null) return; // If player left game
        scpPlayer.setWalkSpeed(scp096.getRole().getWalkSpeed());
        NBTUtils.removeKey(scpPlayer, RAGE_KEY);
        NBTUtils.removeKey(scpPlayer, TARGETS_KEY);
    }

    @Override
    public void initialize(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_096)) {
                players.put(scpPlayer, arena);
            }
        }
    }

    @Override
    public void stop(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            players.remove(scpPlayer);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        players.remove(player);
    }

    @GenericEventHandler
    public void onPlayerShootEntity(PlayerShootEntityEvent event) {
        var targetEntity = event.getTarget();
        if (!(targetEntity instanceof Player player)) return;

        var target = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        if (!players.containsKey(target)) return;

        var shooter = event.getGamePlayer();

        var shooterPlayer = shooter.getPlayer();
        var targetPlayer = target.getPlayer();
        var distance = targetPlayer.getLocation().distanceSquared(shooterPlayer.getLocation());
        if (distance > RAGE_DISTANCE * RAGE_DISTANCE) return;

        tryRage(target, shooter);
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        var damager = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        if (!players.containsKey(damager)) return;

        var targetId = event.getEntity().getEntityId();
        var targets = NBTUtils.getIntArray(player, TARGETS_KEY);
        var cancelled = !ArrayUtils.contains(targets, targetId);
        if (cancelled) event.setCancelled(true);
    }

}
