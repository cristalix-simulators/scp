package dev.matswuuu.scp.role.scp.scp173;

import dev.matswuuu.config.ConfigSupplier;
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
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.mod.IModDeliveryService;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP173Manager implements PlayerGameLifecycle {

    private static final String SCP_173 = "scp-173";

    DamageService damageService;
    ConfigSupplier<SCP173Properties> scp173Config;

    public void blink(Set<UUID> uuids) {
        var props = scp173Config.get();
        for (var playerId : uuids) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue;
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            if (!scpPlayer.isAlive()) continue;

            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyPlayers(scpLocation, props.getBlinkRadius(), GameUtil::isHumanOr343);

            var screenDimmer = ScreenDimmer.builder()
                    .color(Palette.BLACK)
                    .displayTime(props.getBlinkTime().toSeconds())
                    .build();
            Wada.get().getScreenDimmerManager().show(screenDimmer, players);

            for (var p : players) {
                var nearbyPlayer = p.<SCPSessionPlayer>getBungeePlayer();
                var stateMap = nearbyPlayer.getStateMap();
                stateMap.put(PlayerState.SCP_173_BLINKING, System.currentTimeMillis() + props.getBlinkTime().toMillis());
            }
        }
    }

    public void damage(Set<UUID> uuids) {
        var props = scp173Config.get();
        for (var playerId : uuids) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue;
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            if (!scpPlayer.isAlive()) continue;

            var damage = scpPlayer.getRole().getDamage();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, props.getDamageRadius());

            for (var p : players) {
                damageService.damage(p, scpPlayer, damage);
            }
        }
    }

    public void updateWalkSpeed(Set<UUID> uuids) {
        for (var playerId : uuids) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue;
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            if (!scpPlayer.isAlive()) continue;

            scpPlayer.setWalkSpeed(isSeen(scpPlayer) ? 0 : scpPlayer.getRole().getWalkSpeed());
        }
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.subscribe(EntityDamageByEntityEvent.class, this::onEntityDamageByEntity);
        context.subscribe(PlayerMoveEvent.class, this::onPlayerMove);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var uuids = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(SCP_173))
                .map(SCPSessionPlayer::getId)
                .collect(Collectors.toSet());
        var props = scp173Config.get();
        arena.getContext().every(props.getBlinkPeriodTicks(), _ -> blink(uuids));
        arena.getContext().every(props.getUpdateIntervalTicks(), _ -> damage(uuids));
        arena.getContext().every(props.getUpdateIntervalTicks(), _ -> updateWalkSpeed(uuids));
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

        if (isSeen(damager)) {
            event.setCancelled(true);
        }
    }

    private void onPlayerMove(PlayerMoveEvent event) {
        var player = event.getPlayer();
        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        if (scpPlayer == null) return;
        if (!scpPlayer.getRole().getName().equals(SCP_173)) return;
        if (!scpPlayer.isAlive()) return;
        if (!isSeen(scpPlayer)) return;

        var from = event.getFrom();
        var to = event.getTo();
        if (to == null) return;

        if (from.getYaw() != to.getYaw() || from.getPitch() != to.getPitch()) {
            event.setTo(new Location(from.getWorld(), from.getX(), from.getY(), from.getZ(), to.getYaw(), to.getPitch()));
        } else {
            event.setTo(from);
        }
        scpPlayer.setWalkSpeed(0);
    }

    private boolean isSeen(SCPSessionPlayer scpPlayer) {
        var arena = scpPlayer.getArena();
        if (arena == null) return false;

        return GameUtil.getPlayersInCone(arena, scpPlayer.getPlayer(), scp173Config.get().getBlinkRadius()).stream()
                .filter(GameUtil::isHumanOr343)
                .anyMatch(v -> !v.getStateMap().containsKey(PlayerState.SCP_173_BLINKING));
    }

}
