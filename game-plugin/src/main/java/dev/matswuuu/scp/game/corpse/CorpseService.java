package dev.matswuuu.scp.game.corpse;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.flexiblenpc.data.NpcState;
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
    private static final Map<Integer, Duration> CORPSE_LIFETIME = Map.of(
            0, Duration.ofSeconds(45),
            1, Duration.ofSeconds(30),
            2, Duration.ofSeconds(15)
    );

    Map<UUID, CorpseData> corpseMap = new HashMap<>();
    SchedulerService schedulerService;
    IPermissionService permissionService;
    IP13nService p13nService;
    Wada wada;

    @BukkitScheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void clear() {
        var current = System.currentTimeMillis();
        corpseMap.entrySet().removeIf(e -> {
            var data = e.getValue();
            if (current >= data.getRemoveTime()) {
                removeCorpse(data);
                return true;
            } else {
                return false;
            }
        });
    }

    public void spawnCorpse(SCPSessionPlayer scpPlayer, UUID killer, Location location) {
        var playerId = scpPlayer.getId();
        var player = scpPlayer.getPlayer();

        var npcBuilder = FlexibleNPC.builder();
        p13nService.getPersonalization(playerId)
                .thenAccept(p13nData -> {
                    if (p13nData.getAvailableModels().contains(TITS)) {
                        npcBuilder.personalization(TITS);
                    }
                })
                .thenCompose(_ -> permissionService.getPermissionContext(playerId))
                .thenAccept(context -> {
                    var npc = npcBuilder.key("%s-corpse".formatted(playerId))
                            .location(location.add(0.5, 0.5, 0.5))
                            .customName(context.toDisplayName())
                            .bodyRotation((float) player.getLocation().getY())
                            .playerProfile(player.getPlayerProfile())
                            .npcState(NpcState.SIT)
                            .shouldLookAtPlayer(false)
                            .metadata("corpse", true)
                            .metadata("playerId", playerId)
                            .build();
                    wada.getFlexibleNPCManager().add(npc);

                    var corpseLifetime = CORPSE_LIFETIME.get(scpPlayer.getRevivalCount());
                    var removeTime = System.currentTimeMillis() + corpseLifetime.toMillis();

                    var data = corpseMap.put(playerId, new CorpseData(playerId, killer, npc, removeTime));
                    if (data != null) removeCorpse(data);
                });
    }

    public void removeCorpse(CorpseData corpse) {
        var npc = corpse.getNpc();
        wada.getFlexibleNPCManager().remove(npc);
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
