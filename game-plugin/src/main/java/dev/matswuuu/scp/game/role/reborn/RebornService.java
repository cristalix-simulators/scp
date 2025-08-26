package dev.matswuuu.scp.game.role.reborn;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.corpse.CorpseService;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.map.GameMapService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.game.role.reborn.configuration.RebornConfiguration;
import dev.matswuuu.scp.game.role.reborn.event.RebornEvent;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.match.MatchResult;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.GameMode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.multiarena.ArenaStatus;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RebornService implements GameLifecycle {

    SprukkitArenaController<SprukkitArena> arenaController;
    GameService gameService;
    GameRoleService roleService;
    SchedulerService schedulerService;
    CorpseService corpseService;
    RebornConfiguration rebornConfiguration;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        for (var a : arenaController.getActiveArenas()) {
            var arena = (SCPArena) a;
            if (arena.getStatus() != ArenaStatus.STARTED) continue;
            checkPlayers(arena);
            checkReborn(arena);
        }
    }

    @Override
    public void initialize(SCPArena arena) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();
        probabilityMap.putAll(rebornConfiguration.getBasePercent());

        var current = System.currentTimeMillis();
        var wave = current + rebornConfiguration.getWaveTime().toMillis();
        arena.getRebornData().setNextWaveTime(wave);
    }

    private void checkPlayers(SCPArena arena) {
        // Check if player is dead and can not reborn
        for (var scpPlayer : arena.<SCPSessionPlayer>getAllPlayerMap().values()) {
            if (scpPlayer.isAlive()) continue;
            if (scpPlayer.getResult() != null) continue;
            if (canReborn(arena, scpPlayer)) continue;
            gameService.removePlayer(arena, scpPlayer, MatchResult.LOSE, null);
        }
    }

    private void checkReborn(SCPArena arena) {
        var rebornData = arena.getRebornData();

        var waveCount = arena.getWaveCount() + 1;
        if (waveCount == rebornConfiguration.getMaxWave()) return;

        var current = System.currentTimeMillis();
        var nextWave = rebornData.getNextWaveTime();
        if (nextWave <= 0 || nextWave > current) return;

        arena.setWaveCount(waveCount);
        rebornData.setNextWaveTime(current + rebornConfiguration.getWaveTime().toMillis());

        reborn(arena);
    }

    private void reborn(SCPArena arena) {
        new RebornEvent(arena).callEvent();

        var rebornData = arena.getRebornData();
        var rebornGroup = rebornData.getRebornGroup();
        var deadPlayers = GameUtil.getDead(arena, rebornGroup);
        if (deadPlayers.isEmpty()) return;

        if (rebornGroup.equals(GameClass.MTF)) {
            var roleMap = rebornConfiguration.getMtfRebornWave();

            var index = 0;
            role: for (var e : roleMap.sequencedEntrySet()) {
                var roleName = e.getKey();
                var role = roleService.getRole(roleName);
                var last = e.getValue() == -1 ? deadPlayers.size() - 1 - index : e.getValue();
                for (var i = 0; i < last; i++) {
                    if (index >= deadPlayers.size() - 1) break role;
                    var scpPlayer = deadPlayers.get(index++);
                    scpPlayer.setRole(role);
                    roleService.initializePlayerRole(scpPlayer);
                }
            }
        } else if (rebornGroup.equals(GameClass.CHAOS)) {
            var roleMap = rebornConfiguration.getChaosRebornWave();

            var index = 0;
            role: for (var e : roleMap.sequencedEntrySet()) {
                var roleName = e.getKey();
                var role = roleService.getRole(roleName);

                for (var i = 0; i < e.getValue(); i++) {
                    if (index >= deadPlayers.size() - 1) break role;
                    var scpPlayer = deadPlayers.get(index++);
                    scpPlayer.setRole(role);
                    roleService.initializePlayerRole(scpPlayer);
                }
            }
        }

        System.out.println("456 " + deadPlayers);
        gameService.teleportToSpawn(arena.getGameMap(), deadPlayers);

        var rebornFee = rebornConfiguration.getRebornFee();
        var fee = -(rebornFee.get(rebornGroup) * deadPlayers.size());
        var probabilityMap = rebornData.getProbabilityMap();
        var percent = Math.max(rebornConfiguration.getMinPercent(), probabilityMap.get(rebornGroup) + fee);
        probabilityMap.put(rebornGroup, percent);

        for (var player : deadPlayers) {
            player.getPlayer().setFlySpeed(0);
        }

        schedulerService.runTaskLater(() -> {
            System.out.println(789);
            var end = System.currentTimeMillis() + rebornConfiguration.getInvulnerabilityTime().toMillis();
            for (var player : deadPlayers) {
                player.getPlayer().setGameMode(GameMode.ADVENTURE);
                player.getStateMap().put(PlayerState.INVULNERABLE, end);
            }
        }, rebornConfiguration.getTeleportWaitTime().getSeconds() * 20);
    }

    private void addProbability(SCPArena arena, String group, double probability) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();

        var dead = GameUtil.getAlive(arena, group).isEmpty();
        if (dead) {
            probabilityMap.put(group, 0D);
        } else {
            probabilityMap.merge(group, probability, Double::sum);
        }
    }

    private boolean increaseProbability(Map<String, Map<String, Double>> map,
                                        String roleName,
                                        SCPArena arena) {
        // Находим группировки, в списках которых есть та же роль и
        // повышаем шансы на возрождение этих группировок
        var increased = false;

        for (var e : map.entrySet()) {
            var roles = e.getValue();
            if (!roles.containsKey(roleName)) continue;

            increased = true;
            var group = e.getKey();
            var percent = e.getValue().get(roleName);
            addProbability(arena, group, percent);
        }
        return increased;
    }

    public void increaseDeathProbability(SCPArena arena, SCPSessionPlayer deadPlayer) {
        var roleName = deadPlayer.getRole().getSubgroup();
        var rolePercent = rebornConfiguration.getRolePercent();
        if (increaseProbability(rolePercent, roleName, arena)) {
            log.info("Increase death probability for arena {}, player {}, role {}",
                    arena.getData().getId(), deadPlayer.getId(), roleName);
        }
    }

    public void increaseTiedProbability(SCPArena arena, SCPSessionPlayer tiedPlayer) {
        var roleName = tiedPlayer.getRole().getSubgroup();
        var rolePercent = rebornConfiguration.getTiedPercent();
        if (increaseProbability(rolePercent, roleName, arena)) {
            log.info("Increase tied probability for arena {}, player {}, role {}",
                    arena.getData().getId(), tiedPlayer.getId(), roleName);
        }
    }

    public void increaseTiedEscapedProbability(SCPArena arena, SCPSessionPlayer escapedPlayer) {
        var roleName = escapedPlayer.getRole().getSubgroup();
        var rolePercent = rebornConfiguration.getTiedEscapedPercent();
        if (increaseProbability(rolePercent, roleName, arena)) {
            log.info("Increase escaped tied probability for arena {}, player {}, role {}",
                    arena.getData().getId(), escapedPlayer.getId(), roleName);
        }
    }

    public void increaseSCPDamageProbability(SCPArena arena, int damage) {
        var rebornData = arena.getRebornData();
        var totalDealtDamage = rebornData.getDealtSCPDamage() + damage;
        var required = rebornConfiguration.getScpDamage();
        if (totalDealtDamage > required) {
            totalDealtDamage -= required;
            var percent = rebornConfiguration.getScpDamagePercent();
            addProbability(arena, GameClass.MTF, percent);
            log.info("Increase dealt SCP damage probability for arena {}", arena.getData().getId());
        }

        rebornData.setDealtSCPDamage(totalDealtDamage);
    }

    public void increaseOfficeReachPercent(SCPArena arena, SCPSessionPlayer player) {
        var rebornData = arena.getRebornData();
        if (rebornData.isReachedOffice()) return;

        var stayTime = rebornData.getOfficeStayTime().merge(player.getId(), 1_000L, Long::sum);
        if (stayTime >= rebornConfiguration.getOfficeStayTime().toMillis()) {
            rebornData.setReachedOffice(true);
            var percent = rebornConfiguration.getOfficeReachPercent();
            addProbability(arena, GameClass.CHAOS, percent);
            log.info("Increase office reach probability for arena {}, player {}",
                    arena.getData().getId(), player.getId());
        }
    }

    public void increaseStreetReachPercent(SCPArena arena) {
        var rebornData = arena.getRebornData();
        if (rebornData.isReachedStreet()) return;

        rebornData.setReachedStreet(true);
        var percent = rebornConfiguration.getStreetReachPercent();
        addProbability(arena, GameClass.CHAOS, percent);
        log.info("Increase street reach probability for arena {}", arena.getData().getId());
    }

    public boolean canReborn(SCPArena arena, SCPSessionPlayer scpPlayer) {
        var corpse = corpseService.getCorpse(scpPlayer.getId());
        if (corpse != null) return true;

        var group = scpPlayer.getRole().getGroup();
        var rebornData = arena.getRebornData();
        return rebornData.getProbabilityMap().getOrDefault(group, 0D) > 0;
    }

}
