package dev.matswuuu.scp.game.item.scp;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.arena.SCPArena;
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
import ru.cristalix.wada.Wada;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP428VManagerImpl implements SCP428VManager, GameLifecycle {

    private static final String TIME_TRAVELLER = "time-traveller";

    Map<UUID, NavigableMap<Long, Data>> pointMap = new HashMap<>();
    CooldownService cooldownService;
    Wada wada;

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

        var id = "time-travel";
        if (cooldownService.hasCooldown(scpPlayer, id)) {
            var cooldown = cooldownService.getCooldown(scpPlayer, id) - System.currentTimeMillis();
            var timeLeft = TimeFormatter.ofMilliseconds(cooldown)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            wada.getAlertManager().sendToastMessage(scpPlayer.getPlayer(),
                    I18n.of(SCPi18n.SCP_UTIL_COOLDOWN, timeLeft));
        } else {
            var travelTime = NBTUtils.getLong(itemStack, ItemNBT.SCP_428_V_TIME);
            var past = System.currentTimeMillis() - travelTime;
            var data = points.floorEntry(past).getValue();
            var player = scpPlayer.getPlayer();
            player.teleport(data.location());
            scpPlayer.setHealth(data.health());
            scpPlayer.setStamina(data.stamina());

            points.clear();

            var cooldown = NBTUtils.getLong(itemStack, ItemNBT.COOLDOWN);
            cooldownService.setCachedCooldown(scpPlayer, id, cooldown, TimeUnit.MILLISECONDS);
            player.setCooldown(itemStack.getType(), (int) (cooldown / 50));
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

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        pointMap.remove(player.getId());
    }

    private record Data(Location location, double health, int stamina) {

    }

}
