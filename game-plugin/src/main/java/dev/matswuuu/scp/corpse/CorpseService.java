package dev.matswuuu.scp.corpse;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.flexiblenpc.data.NpcState;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.p13n.IP13nService;
import ru.cristalix.core.permissions.IPermissionService;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CorpseService implements GameLifecycle {

    private static final UUID TITS = UUID.fromString("1872be06-e3a0-4e30-9f11-38944c4389de");
    private static final Map<Integer, Duration> CORPSE_LIFETIME = Map.of(
            0, Duration.ofSeconds(45),
            1, Duration.ofSeconds(30),
            2, Duration.ofSeconds(15)
    );

    Map<UUID, CorpseData> corpseMap = new HashMap<>();
    IPermissionService permissionService;
    GameService gameService;

    @Override
    public void stop(GameSCPArena arena) {
        for (var data : corpseMap.values()) {
            removeCorpse(data);
        }
        corpseMap.clear();
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(20, _ -> clear());
        context.subscribe(PlayerQuitEvent.class, this::onPlayerQuit);
        context.subscribe(PlayerDeathEvent.class, this::onPlayerDeath);
    }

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

    public void spawnCorpse(SCPSessionPlayer scpPlayer, UUID killer, boolean killedBySCP, Location location) {
        var playerId = scpPlayer.getId();
        var player = scpPlayer.getPlayer();

        var npcBuilder = FlexibleNPC.builder();
        IP13nService.get().getPersonalization(playerId)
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

                    var corpseLifetime = CORPSE_LIFETIME.get(scpPlayer.getRevivalCount());
                    var removeTime = System.currentTimeMillis() + corpseLifetime.toMillis();

                    var data = corpseMap.put(playerId, new CorpseData(playerId, killer, killedBySCP, npc, removeTime));
                    Wada.get().getFlexibleNPCManager().add(npc);
                    if (data != null) removeCorpse(data);
                });
    }

    public void removeCorpse(CorpseData corpse) {
        var npc = corpse.getNpc();
        Wada.get().getFlexibleNPCManager().remove(npc);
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
        reviveCorpse(corpse, corpse.getNpc().getLocation());
    }

    public void reviveCorpse(CorpseData corpse, Location location) {
        var bukkitTarget = Bukkit.getPlayer(corpse.getOwnerId());
        if (bukkitTarget == null) return;
        var scpPlayer = bukkitTarget.<SCPSessionPlayer>getBungeePlayer();
        scpPlayer.getArena().getContext().after(_ -> {
            var revivalCount = scpPlayer.getRevivalCount();
            scpPlayer.setRevivalCount(revivalCount + 1);

            var player = scpPlayer.getPlayer();
            scpPlayer.setDead(false);
            player.spigot().respawn();
            player.setGameMode(GameMode.ADVENTURE);
            player.setAllowFlight(false);
            player.setFlying(false);
            player.setFlySpeed(1);
            player.teleport(location.clone().add(0, 1, 0));

            var arena = scpPlayer.getArena();
            gameService.updatePlayers(arena, arena.getPlayers());
        });
    }

    public void onPlayerQuit(PlayerQuitEvent event) {
        removeCorpse(event.getPlayer());
    }

    public void onPlayerDeath(PlayerDeathEvent event) {
        var player = event.getEntity();
        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        if (!scpPlayer.getRole().isSpawnCorpse()) return;

        var killer = player.getKiller();
        var killerSession = killer == null ? null : killer.<SCPSessionPlayer>getBungeePlayer();
        var killedBySCP = killerSession != null && killerSession.getRole().getGroup().equals(GameClass.SCP);
        var original = player.getLocation().clone();
        var location = original.clone();
        while (location.getBlock().getType().isSolid()) {
            location = location.subtract(0, 0.15, 0);
            if (location.getY() == 0) {
                location = original.clone();
                break;
            }
        }

        location = location.subtract(0, 1, 0);
        location.setYaw(original.getYaw() + RandomUtils.nextFloat(0, 70) - 35);
        location.setPitch(RandomUtils.nextFloat(25, 75));
        spawnCorpse(scpPlayer, killer == null ? null : killer.getUniqueId(), killedBySCP, location);
    }

}
