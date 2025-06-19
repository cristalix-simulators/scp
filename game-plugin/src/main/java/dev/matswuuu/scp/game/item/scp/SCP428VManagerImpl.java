package dev.matswuuu.scp.game.item.scp;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.GameLifecycle;
import dev.matswuuu.scp.game.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP428VManagerImpl implements SCP428VManager, GameLifecycle {

    private static final String TIME_TRAVELLER = "time-traveller";

    Map<UUID, NavigableMap<Long, Location>> pointMap = new HashMap<>();
    CooldownService cooldownService;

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

            var map = e.getValue();
            var playerLocation = player.getLocation();
            map.put(System.currentTimeMillis(), playerLocation);
        }
    }

    @Override
    public void travel(SCPPlayer scpPlayer, ItemStack itemStack) {
        var points = pointMap.get(scpPlayer.getId());
        if (points == null) {
            throw new IllegalStateException("Player %s is not tracked".formatted(scpPlayer.getId()));
        }

        var id = "time-travel";
        if (cooldownService.hasCooldown(scpPlayer, id)) {
            var cooldown = cooldownService.getCooldown(scpPlayer, id);
            var timeLeft = TimeFormatter.ofMilliseconds(cooldown)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            I18n.sendTranslatableMessage(scpPlayer.getPlayer(), SCPi18n.SCP_UTIL_COOLDOWN, timeLeft);
        } else {
            var travelTime = NBTUtils.getLong(itemStack, ItemNBT.SCP_428_V_TIME);
            var past = System.currentTimeMillis() - travelTime;
            var location = points.floorEntry(past).getValue();
            scpPlayer.getPlayer().teleport(location);
            points.clear();
            cooldownService.setCachedCooldown(scpPlayer, id, travelTime, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void initialize(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(TIME_TRAVELLER)) {
                pointMap.put(scpPlayer.getId(), new TreeMap<>(Comparator.reverseOrder()));
            }
        }
    }

    @Override
    public void stop(SCPArena arena) {
        for (var playersId : arena.getPlayersIds()) {
            pointMap.remove(playersId);
        }
    }

}
