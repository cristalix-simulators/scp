package dev.matswuuu.scp.role.scp.scp096;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.GameClass;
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
import ru.cristalix.core.event.EventContext;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP096Manager implements PlayerGameLifecycle {

    private static final String SCP_096 = "scp-096";
    private static final String RAGE_KEY = "scp-096-rage";
    private static final String TARGETS_KEY = "scp-096-targets";

    ConfigSupplier<SCP096Properties> scp096Config;

    /**
     * Only humans and SCP-343 may trigger SCP-096 rage. SCP-035 is explicitly
     * excluded by name and subgroup (same pattern as DoorService): its role
     * keeps SCP group, but after rejoin a stale/transient role must never
     * count as a human trigger.
     */
    private boolean canTriggerRage(SCPPlayer player) {
        if (player == null || player.getRole() == null) return false;
        var role = player.getRole();
        if (GameClass.SCP_035.equals(role.getName())
                || GameClass.SCP_035.equals(role.getSubgroup())) return false;
        if (player instanceof SCPSessionPlayer sessionPlayer && !sessionPlayer.isAlive()) return false;
        return GameUtil.isHuman(player)
                || GameClass.SCP_343.equals(role.getName());
    }

    public void checkPlayersInCone(Set<UUID> uuids) {
        var props = scp096Config.get();
        for (var id : uuids) {
            var player = Bukkit.getPlayer(id);
            if (player == null) continue;

            var scp096 = player.<SCPSessionPlayer>getBungeePlayer();
            if (!scp096.isAlive()) continue;

            var arena = scp096.getArena();
            GameUtil.getPlayersInCone(arena, player, props.getRageDistance()).stream()
                    .filter(this::canTriggerRage)
                    .filter(v -> !v.getStateMap().containsKey(PlayerState.SCP_173_BLINKING))
                    .findFirst()
                    .ifPresent(target -> tryRage(scp096, target));
        }
    }

    private void rage(SCPSessionPlayer scp096, SCPPlayer target) {
        var props = scp096Config.get();
        var scpPlayer = scp096.getPlayer();
        var targetPlayer = target.getPlayer();

        var targets = NBTUtils.getIntArray(scpPlayer, TARGETS_KEY);
        targets = ArrayUtils.add(targets, targetPlayer.getEntityId());
        NBTUtils.setIntArray(scpPlayer, TARGETS_KEY, targets);

        var rageStart = NBTUtils.getLong(scpPlayer, RAGE_KEY);
        var passed = System.currentTimeMillis() - rageStart;
        var duration = Math.max(0, props.getRageDuration().toMillis() - passed);
        GameUtil.glow(scpPlayer, targetPlayer, duration);
    }

    private void tryRage(SCPSessionPlayer scp096, SCPPlayer target) {
        var props = scp096Config.get();
        var scpPlayer = scp096.getPlayer();

        var isRaged = NBTUtils.hasKey(scpPlayer, RAGE_KEY);
        if (isRaged) {
            rage(scp096, target);
        } else {
            CooldownUtils.execute(scp096.getPlayer().getName(), "scp096-rage", () -> {
                NBTUtils.setLong(scpPlayer, RAGE_KEY, System.currentTimeMillis());

                rage(scp096, target);

                scp096.setWalkSpeed(0);
                var arena = scp096.getArena();
                arena.getContext().after((int) props.getRageAnimationDuration().toSeconds() * 20,
                        _ -> scp096.setWalkSpeed(props.getRageSpeed()));
                arena.getContext().after(props.getRageDuration().toSeconds() * 20, _ -> calmDown(scp096));
            }, props.getRageDuration().toMillis() + props.getRageCooldown().toMillis(), TimeUnit.MILLISECONDS);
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
        var uuids = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(SCP_096))
                .map(SCPSessionPlayer::getId)
                .collect(Collectors.toSet());
        arena.getContext().every(scp096Config.get().getUpdateIntervalTicks(), _ -> checkPlayersInCone(uuids));
    }

    private void onPlayerShootEntity(PlayerShootEntityEvent event) {
        var targetEntity = event.getTarget();
        if (!(targetEntity instanceof Player player)) return;

        SCPSessionPlayer target = player.getBungeePlayer();
        if (target == null || target.getRole() == null) return;
        if (!target.getRole().getName().equals(SCP_096)) return;

        var shooter = event.getGamePlayer();
        if (!canTriggerRage(shooter)) return;

        var shooterPlayer = shooter.getPlayer();
        var targetPlayer = target.getPlayer();
        var distance = targetPlayer.getLocation().distanceSquared(shooterPlayer.getLocation());
        var rageDistance = scp096Config.get().getRageDistance();
        if (distance > rageDistance * rageDistance) return;

        tryRage(target, shooter);
    }

    private void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        SCPSessionPlayer damager = player.getBungeePlayer();
        if (!damager.getRole().getName().equals(SCP_096)) return;

        var targetId = event.getEntity().getEntityId();
        var targets = NBTUtils.getIntArray(player, TARGETS_KEY);
        var cancelled = !ArrayUtils.contains(targets, targetId);
        if (cancelled) event.setCancelled(true);
    }

}
