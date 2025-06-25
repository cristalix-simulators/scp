package dev.matswuuu.scp.game.corpse;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.service.wada.npc.FlexibleNpcService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import dev.matswuuu.sprukkit.wada.npc.DefaultSprukkitNPC;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.p13n.IP13nService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.module.npc.NpcState;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CorpseService {

    private static final UUID TITS = UUID.fromString("1872be06-e3a0-4e30-9f11-38944c4389de");
    private static final Duration CORPSE_LIFETIME = Duration.ofSeconds(45);

    Map<UUID, CorpseData> corpseMap = new HashMap<>();
    SchedulerService schedulerService;
    IPermissionService permissionService;
    IP13nService p13nService;
    FlexibleNpcService npcService;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void clear() {
        var current = System.currentTimeMillis();
        var lifeTime = CORPSE_LIFETIME.toMillis();

        var iterator = corpseMap.entrySet().iterator();
        while (iterator.hasNext()) {
            var data = iterator.next().getValue();
            if (data.getSpawnTime() + lifeTime < current) {
                iterator.remove();
                removeCorpse(data);
            }
        }
    }

    public void spawnCorpse(Player player, UUID killer, Location location) {
        var playerId = player.getUniqueId();
        var npc = new DefaultSprukkitNPC(location.add(0.5, 0.5, 0.5), "%s-corpse".formatted(playerId));
        p13nService.getPersonalization(playerId)
                .thenAccept(p13nData -> {
                    if (p13nData.getAvailableModels().contains(TITS)) {
                        npc.setP13n(TITS);
                    }
                })
                .thenCompose(_ -> permissionService.getPermissionContext(playerId))
                .thenAccept(context -> {
                    npc.setName(context.toDisplayName());
                    npc.setLookAtPlayer(false);
                    npc.setState(NpcState.SIT);
                    npc.setBodyYaw(player.getLocation().getYaw());
                    npc.setPlayerProfile(player.getPlayerProfile());
                    npc.putMetadata("corpse", true);
                    npc.putMetadata("playerId", playerId);
                    npcService.addNpc(npc.getKey(), npc);

                    var data = corpseMap.put(playerId, new CorpseData(playerId, killer, npc));
                    if (data != null) removeCorpse(data);
                });
    }

    public void removeCorpse(CorpseData corpse) {
        var npc = corpse.getNpc();
        npcService.removeNpc(npc);
        npc.putMetadata("removed", true);
    }

    public void removeCorpse(Player player) {
        var data = corpseMap.remove(player.getUniqueId());
        if (data != null) removeCorpse(data);
    }

    public CorpseData getCorpse(UUID playerId) {
        return corpseMap.get(playerId);
    }

    public void reviveCorpse(CorpseData corpse) {
        schedulerService.runTask(() -> {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(corpse.getOwnerId());

            var revivalCount = scpPlayer.getRevivalCount();
            scpPlayer.setRevivalCount(revivalCount + 1);

            var player = scpPlayer.getPlayer();
            player.spigot().respawn();
            player.setGameMode(GameMode.ADVENTURE);
            player.teleport(corpse.getNpc().getLocation().clone().add(0, 1, 0));
        });
    }

}
