package dev.matswuuu.scp.item.scp;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.item.ItemCooldownService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.event.item.PlayerAttemptTeleportEvent;
import dev.matswuuu.scp.plugin.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP428VManagerImpl implements SCP428VManager, PlayerGameLifecycle {

    private static final String TIME_TRAVELLER = "time-traveller";

    Map<UUID, NavigableMap<Long, Data>> pointMap = new HashMap<>();
    ItemCooldownService itemCooldownService;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void savePoints() {
        var iterator = pointMap.entrySet().iterator();
        while (iterator.hasNext()) {
            var e = iterator.next();
            var playerId = e.getKey();
            var player = Bukkit.getPlayer(playerId);
            if (player == null) {
                iterator.remove();
                continue;
            }

            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            if (!scpPlayer.getRole().getName().equals(TIME_TRAVELLER)) {
                iterator.remove();
                continue;
            }

            var data = new Data(player.getLocation(), scpPlayer.getHealth(), scpPlayer.getStamina());
            e.getValue().put(System.currentTimeMillis(), data);
        }
    }

    @Override
    public void travel(SCPPlayer scpPlayer, ItemStack itemStack) {
        var points = pointMap.get(scpPlayer.getId());
        if (points == null) {
            throw new IllegalStateException("Player %s is not tracked".formatted(scpPlayer.getId()));
        }

        if (itemCooldownService.hasCooldown(scpPlayer, itemStack)) {
            itemCooldownService.notifyCooldown(scpPlayer, itemStack);
        } else {
            var travelTime = NBTUtils.getLong(itemStack, SCPNBT.SCP_428_V_TIME);
            var past = System.currentTimeMillis() - travelTime;
            var data = points.floorEntry(past).getValue();

            var player = scpPlayer.getPlayer();
            var event = new PlayerAttemptTeleportEvent(player, player.getLocation(), data.location());
            event.callEvent();
            if (event.isCancelled()) return;

            player.setFallDistance(0);
            player.setVelocity(new Vector());
            player.teleport(event.getTo());
            scpPlayer.setHealth(data.health());
            scpPlayer.setStamina(data.stamina());

            points.clear();
            itemCooldownService.setCooldown(scpPlayer, itemStack);
        }
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(TIME_TRAVELLER)) {
                pointMap.put(scpPlayer.getId(), new TreeMap<>(Comparator.reverseOrder()));
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var playersId : arena.getPlayersIds()) {
            pointMap.remove(playersId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        pointMap.remove(player.getId());
    }

    private record Data(Location location, double health, int stamina) {

    }

}
