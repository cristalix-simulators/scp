package dev.matswuuu.scp.role.reborn;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.corpse.CorpseService;
import dev.matswuuu.scp.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.reborn.configuration.RebornConfig;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.map.item.MapItemService;
import dev.matswuuu.scp.match.MatchResult;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;
import org.bukkit.GameMode;
import org.bukkit.event.entity.PlayerDeathEvent;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;

import java.util.Map;

@Slf4j
public class RebornService implements GameLifecycle {

    private final IArenaController<IArena> arenaController;
    private final GameService gameService;
    private final GameRoleService roleService;
    private final CorpseService corpseService;
    private final ConfigSupplier<RebornConfig> rebornConfig;
    private final MapItemService mapItemService;

    public RebornService(IArenaController<IArena> arenaController,
                         GameService gameService,
                         GameRoleService roleService,
                         CorpseService corpseService,
                         ConfigSupplier<RebornConfig> rebornConfig,
                         MapItemService mapItemService) {
        this.arenaController = arenaController;
        this.gameService = gameService;
        this.roleService = roleService;
        this.corpseService = corpseService;
        this.rebornConfig = rebornConfig;
        this.mapItemService = mapItemService;
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        arena.getContext().every(20, _ -> update(arena));
    }

    private void update(GameSCPArena arena) {
        if (arena.getStatus() != ArenaStatus.STARTED) return;
        checkPlayers(arena);
        checkReborn(arena);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();
        probabilityMap.putAll(rebornConfig.get().getBasePercent());

        var current = System.currentTimeMillis();
        var wave = current + rebornConfig.get().getWaveTime().toMillis();
        arena.getRebornData().setNextWaveTime(wave);
    }

    private void checkPlayers(GameSCPArena arena) {
        // Check if player is dead and can not reborn
        for (var player : arena.getPlayers()) {
            SCPSessionPlayer scpPlayer = player.getBungeePlayer();
            if (scpPlayer.isAlive()) continue;
            if (scpPlayer.getResult() != null) continue;
            if (canReborn(arena, scpPlayer)) continue;
            gameService.removePlayer(arena, scpPlayer, MatchResult.LOSE, null);
        }
    }

    private void checkReborn(GameSCPArena arena) {
        var rebornData = arena.getRebornData();

        var waveCount = arena.getWaveCount() + 1;
        if (waveCount == rebornConfig.get().getMaxWave()) return;

        var current = System.currentTimeMillis();
        var nextWave = rebornData.getNextWaveTime();
        if (nextWave <= 0 || nextWave > current) return;

        arena.setWaveCount(waveCount);
        rebornData.setNextWaveTime(current + rebornConfig.get().getWaveTime().toMillis());

        reborn(arena);
    }

    private void reborn(GameSCPArena arena) {
        mapItemService.spawnItems(arena);

        var rebornData = arena.getRebornData();
        var rebornGroup = rebornData.getRebornGroup();
        var deadPlayers = GameUtil.getDead(arena, rebornGroup);
        if (deadPlayers.isEmpty()) return;

        log.info("Reborning players for arena {}", arena.getId());

        if (rebornGroup.equals(GameClass.MTF)) {
            var roleMap = rebornConfig.get().getMtfRebornWave();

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
            var roleMap = rebornConfig.get().getChaosRebornWave();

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
        roleService.teleportToSpawn(arena, deadPlayers);

        var rebornFee = rebornConfig.get().getRebornFee();
        var fee = -(rebornFee.get(rebornGroup) * deadPlayers.size());
        var probabilityMap = rebornData.getProbabilityMap();
        var percent = Math.max(rebornConfig.get().getMinPercent(), probabilityMap.get(rebornGroup) + fee);
        probabilityMap.put(rebornGroup, percent);

        for (var player : deadPlayers) {
            player.getPlayer().setFlySpeed(0);
        }

        var context = arena.getContext();
        context.after(rebornConfig.get().getTeleportWaitTime().getSeconds() * 20, _ -> {
            var end = System.currentTimeMillis() + rebornConfig.get().getInvulnerabilityTime().toMillis();
            for (var scpPlayer : deadPlayers) {
                var player = scpPlayer.getPlayer();
                if (player == null) continue; // If player left

                player.setGameMode(GameMode.ADVENTURE);
                scpPlayer.getStateMap().put(PlayerState.INVULNERABLE, end);
            }

            gameService.updatePlayers(arena, arena.getPlayers());
        });
    }

    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {
        var target = event.getTargetPlayer();
        var damage = event.getDamage();

        if (target.getRole().getGroup().equals(GameClass.SCP)) {
            increaseSCPDamageProbability(target, damage);
        }
    }

    public void onPlayerDeath(PlayerDeathEvent event, GameSCPArena arena) {
        var scpPlayer = event.getEntity().<SCPSessionPlayer>getBungeePlayer();
        changeDeathProbability(arena, scpPlayer);

        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            changeTiedProbability(scpPlayer, false);
        }
    }

    private void addProbability(GameSCPArena arena, String group, double probability) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();

        var dead = GameUtil.getAlive(arena, group).isEmpty();
        if (dead) {
            probabilityMap.put(group, 0D);
        } else {
            probabilityMap.merge(group, probability, Double::sum);
        }
    }

    private boolean changeProbability(Map<String, Map<String, Double>> map,
                                      String roleName,
                                      GameSCPArena arena,
                                      boolean add) {
        // Находим группировки, в списках которых есть та же роль и
        // повышаем шансы на возрождение этих группировок
        var increased = false;

        for (var e : map.entrySet()) {
            var roles = e.getValue();
            if (!roles.containsKey(roleName)) continue;

            increased = true;
            var group = e.getKey();
            var percent = e.getValue().get(roleName);
            addProbability(arena, group, add ? percent : -percent);
        }
        return increased;
    }

    public void changeDeathProbability(GameSCPArena arena,
                                       SCPSessionPlayer deadPlayer) {
        var roleName = deadPlayer.getRole().getSubgroup();
        var rolePercent = rebornConfig.get().getRolePercent();
        if (changeProbability(rolePercent, roleName, arena, true)) {
            log.info("Increase death probability for arena {}, player {}, role {}",
                    arena.getData().getId(), deadPlayer.getId(), roleName);
        }
    }

    public void changeTiedProbability(SCPSessionPlayer tiedPlayer, boolean add) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(tiedPlayer.getId());
        var roleName = tiedPlayer.getRole().getSubgroup();
        var rolePercent = rebornConfig.get().getTiedPercent();
        if (changeProbability(rolePercent, roleName, arena, add)) {
            log.info("Increase tied probability for arena {}, player {}, role {}",
                    arena.getData().getId(), tiedPlayer.getId(), roleName);
        }
    }

    public void changeTiedEscapedProbability(SCPSessionPlayer escapedPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(escapedPlayer.getId());
        var roleName = escapedPlayer.getRole().getSubgroup();
        var rolePercent = rebornConfig.get().getTiedEscapedPercent();
        if (changeProbability(rolePercent, roleName, arena, true)) {
            log.info("Increase escaped tied probability for arena {}, player {}, role {}",
                    arena.getData().getId(), escapedPlayer.getId(), roleName);
        }
    }

    public void increaseSCPDamageProbability(SCPPlayer scpPlayer, double damage) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        var rebornData = arena.getRebornData();
        var totalDealtDamage = rebornData.getDealtSCPDamage() + damage;
        var required = rebornConfig.get().getScpDamage();
        if (totalDealtDamage > required) {
            totalDealtDamage -= required;
            var percent = rebornConfig.get().getScpDamagePercent();
            addProbability(arena, GameClass.MTF, percent);
            log.info("Increase dealt SCP damage probability for arena {}", arena.getData().getId());
        }

        rebornData.setDealtSCPDamage(totalDealtDamage);
    }

    public void increaseOfficeReachPercent(SCPSessionPlayer scpPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        var rebornData = arena.getRebornData();
        if (rebornData.isReachedOffice()) return;

        var stayTime = rebornData.getOfficeStayTime().merge(scpPlayer.getId(), 500L, Long::sum);
        if (stayTime >= rebornConfig.get().getOfficeStayTime().toMillis()) {
            rebornData.setReachedOffice(true);
            var percent = rebornConfig.get().getOfficeReachPercent();
            addProbability(arena, GameClass.CHAOS, percent);
            log.info("Increase office reach probability for arena {}, player {}",
                    arena.getData().getId(), scpPlayer.getId());
        }
    }

    public void increaseStreetReachPercent(SCPSessionPlayer scpPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        var rebornData = arena.getRebornData();
        if (rebornData.isReachedStreet()) return;

        rebornData.setReachedStreet(true);
        var percent = rebornConfig.get().getStreetReachPercent();
        addProbability(arena, GameClass.CHAOS, percent);
        log.info("Increase street reach probability for arena {}", arena.getData().getId());
    }

    public boolean canReborn(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var corpse = corpseService.getCorpse(scpPlayer.getId());
        if (corpse != null) return true;

        var group = scpPlayer.getRole().getGroup();
        var rebornData = arena.getRebornData();
        return rebornData.getProbabilityMap().getOrDefault(group, 0D) > 0;
    }

}
