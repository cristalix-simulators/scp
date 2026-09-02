package dev.matswuuu.scp.role.reborn;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.corpse.CorpseService;
import dev.matswuuu.scp.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.reborn.configuration.RebornConfig;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.map.item.MapItemService;
import dev.matswuuu.scp.match.MatchResult;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.util.PlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.reactiveprogress.IReactiveProgressManager;
import gg.cristalix.wada.component.reactiveprogress.data.type.ScreenReactiveProgress;
import gg.cristalix.wada.component.sidetextview.ISideTextView;
import gg.cristalix.wada.component.sidetextview.data.SideText;
import gg.cristalix.wada.math.Relative;
import gg.cristalix.wada.math.V3;
import jdk.jshell.execution.Util;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.EnumGamemode;
import net.minecraft.server.v1_12_R1.PacketPlayOutGameStateChange;
import net.minecraft.server.v1_12_R1.PacketPlayOutPlayerInfo;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.Validate;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.util.UtilEntity;
import ru.cristalix.core.util.UtilLegacy;
import ru.cristalix.core.util.UtilNetty;
import ru.cristalix.core.util.UtilPlayer;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class RebornService implements PlayerGameLifecycle {

    private final IArenaController<IArena> arenaController;
    private final GameService gameService;
    private final GameRoleService roleService;
    private final CorpseService corpseService;
    private final ConfigSupplier<RebornConfig> rebornConfig;
    private final MapItemService mapItemService;

    private final Set<UUID> waitingRespawn = new HashSet<>();
    private final Map<UUID, ScreenReactiveProgress> rebornProgress = new HashMap<>();
    private final Map<UUID, Set<UUID>> progressViewers = new HashMap<>();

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
        EventContext context = arena.getContext();
        context.every(20, _ -> update(arena));
        context.subscribe(PlayerTeleportEvent.class, this::onPlayerTeleport);
        context.subscribe(PlayerDamageTargetEvent.class, this::onPlayerDamageTarget);
        context.subscribe(PlayerDeathEvent.class, this::onPlayerDeath);
    }

    private void update(GameSCPArena arena) {
        if (arena.getStatus() != ArenaStatus.STARTED) return;
        enforceInvariant(arena);
        checkPlayers(arena);
        checkReborn(arena);
        visualize(arena);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();
        probabilityMap.putAll(rebornConfig.get().getBasePercent());
        enforceInvariant(arena);

        var current = System.currentTimeMillis();
        var wave = current + rebornConfig.get().getWaveTime().toMillis();
        arena.getRebornData().setNextWaveTime(wave);
    }

    @Override
    public void stop(GameSCPArena arena) {
        hideVisuals(arena);
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        waitingRespawn.remove(player.getId());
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

        // Счётчики зон Хаоса сбрасываются после возрождения любой из группировок
        rebornData.resetZoneEvents();

        reborn(arena);
    }

    private void reborn(GameSCPArena arena) {
        mapItemService.spawnItems(arena);

        var rebornData = arena.getRebornData();
        var rebornGroup = selectRebornGroup(rebornData.getProbabilityMap());
        if (rebornGroup == null) return;
        var deadPlayers = GameUtil.getDead(arena, rebornGroup).stream()
                .filter(p -> p.getResult() == null)
                .filter(p -> p.getPlayer() != null)
                // Не забираем на волну игроков, чей труп прямо сейчас оживляет SCP-049
                .filter(p -> {
                    var corpse = corpseService.getCorpse(p.getId());
                    return corpse == null || corpse.getRevivalTime() <= 0;
                })
                .toList();
        if (deadPlayers.isEmpty()) return;

        log.info("Reborning players for arena {}", arena.getId());

        var shuffled = new ArrayList<>(deadPlayers);
        Collections.shuffle(shuffled);

        if (rebornGroup.equals(GameClass.MTF)) {
            var roleMap = rebornConfig.get().getMtfRebornWave();

            var index = 0;
            role: for (var e : roleMap.sequencedEntrySet()) {
                var roleName = e.getKey();
                var role = roleService.getRole(roleName);
                var count = e.getValue() == -1 ? shuffled.size() - index : e.getValue();
                for (var i = 0; i < count; i++) {
                    if (index >= shuffled.size()) break role;
                    var scpPlayer = shuffled.get(index++);
                    scpPlayer.setRole(role);
                    roleService.initializePlayerRole(scpPlayer);
                }
            }
        } else if (rebornGroup.equals(GameClass.CHAOS)) {
            var roleMap = rebornConfig.get().getChaosRebornWave();

            var index = 0;
            var iterator = roleMap.sequencedEntrySet().iterator();
            while (index < shuffled.size()) {
                if (!iterator.hasNext()) {
                    iterator = roleMap.sequencedEntrySet().iterator();
                }
                var e = iterator.next();
                var roleName = e.getKey();
                var role = roleService.getRole(roleName);
                for (var i = 0; i < e.getValue() && index < shuffled.size(); i++) {
                    var scpPlayer = shuffled.get(index++);
                    scpPlayer.setRole(role);
                    roleService.initializePlayerRole(scpPlayer);
                }
            }
        }

        roleService.teleportToSpawn(arena, shuffled);

        var rebornFee = rebornConfig.get().getRebornFee();
        var fee = -(rebornFee.get(rebornGroup) * shuffled.size());
        addProbability(arena, rebornGroup, fee);

        for (var scpPlayer : shuffled) {
            waitingRespawn.add(scpPlayer.getId());
            Player player = scpPlayer.getPlayer();
            var entityPlayer = PlayerUtil.getEntity(player);

            var playerInfoPacket = new PacketPlayOutPlayerInfo();
            playerInfoPacket.a = PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_GAME_MODE;
            playerInfoPacket.b.add(new PacketPlayOutPlayerInfo.PlayerInfoData(
                    entityPlayer.getProfile(),
                    entityPlayer.ping,
                    EnumGamemode.ADVENTURE,
                    entityPlayer.listName
            ));
            PlayerUtil.sendPacket(player, playerInfoPacket);
            PlayerUtil.sendPacket(player, new PacketPlayOutGameStateChange(3, 3.0F));

            MovementInput movementInput = MovementInput.builder()
                    .allowBackwards(false)
                    .allowForward(false)
                    .allowShift(false)
                    .allowLeft(false)
                    .allowRight(false)
                    .allowJumps(false)
                    .allowSprint(false)
                    .build();
            IDisplayService.get().sendMovementInput(player.getUniqueId(), movementInput);
        }

        var context = arena.getContext();
        context.after(rebornConfig.get().getTeleportWaitTime().getSeconds() * 20, _ -> {
            var end = System.currentTimeMillis() + rebornConfig.get().getInvulnerabilityTime().toMillis();
            for (var scpPlayer : shuffled) {
                var player = scpPlayer.getPlayer();
                waitingRespawn.remove(scpPlayer.getId());
                if (player == null) continue; // If player left

                scpPlayer.setDead(false);
                corpseService.removeCorpse(player);
                player.setGameMode(GameMode.ADVENTURE);
                roleService.initializePlayerRole(scpPlayer);
                scpPlayer.getStateMap().put(PlayerState.INVULNERABLE, end);
            }

            gameService.updatePlayers(arena, arena.getPlayers());
        });
    }

    private String selectRebornGroup(Map<String, Double> probabilityMap) {
        var eligible = probabilityMap.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .toList();
        if (eligible.isEmpty()) return null;

        var total = eligible.stream().mapToDouble(Map.Entry::getValue).sum();
        var roll = RandomUtils.nextDouble(0, total);
        double cumulative = 0;
        String last = null;
        for (var e : eligible) {
            last = e.getKey();
            cumulative += e.getValue();
            if (roll < cumulative) return last;
        }
        return last;
    }

    public void visualize(GameSCPArena arena) {
        UUID arenaId = arena.getId();
        var progressManager = Wada.get().getReactiveProgressManager();
        var sideTextView = Wada.get().getSideTextView();

        var current = System.currentTimeMillis();
        var nextWave = arena.getRebornData().getNextWaveTime();
        if (nextWave <= current) {
            hideVisuals(arena);
            return;
        }

        var viewers = getRebornViewers(arena);

        var progress = rebornProgress.get(arenaId);
        if (progress == null || progress.getEndTimestamp() != nextWave) {
            if (progress != null) {
                progressManager.remove(progress, progressManager.getProgressViewers(progress));
            }

            progress = ScreenReactiveProgress.builder()
                    .relative(Relative.TOP)
                    .position(new V3(0, 16))
                    .hideOnTab(true)
                    .adjustForTimer(true)
                    .timestamp((nextWave - current) / 1000D)
                    .text(getTimerText(arena))
                    .build();

            rebornProgress.put(arenaId, progress);
            progressViewers.remove(arenaId);
        }

        var chanceText = arena.getRebornData().getProbabilityMap().entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(e -> getGroupDisplayName(e.getKey()) + " §7- §a" + Math.round(e.getValue() * 100) + "%")
                .collect(Collectors.joining("\n"));

        updateViewers(arena, progressManager, sideTextView, progress, chanceText, viewers);

        progressManager.setText(progress, getTimerText(arena));
        viewers.forEach(sideTextView::removeAll);
        sideTextView.show(sideText(chanceText), viewers);
    }

    private SideText sideText(String text) {
        return SideText.builder()
                .text(text)
                .relative(Relative.TOP_RIGHT)
                .build();
    }

    private Collection<Player> getRebornViewers(GameSCPArena arena) {
        return arena.getPlayers().stream()
                .map(Player::<SCPSessionPlayer>getBungeePlayer)
                .filter(Objects::nonNull)
                .filter(scpPlayer -> scpPlayer.getResult() == null)
                .filter(scpPlayer -> !scpPlayer.isAlive())
                .filter(scpPlayer -> !waitingRespawn.contains(scpPlayer.getId()))
                .map(SCPSessionPlayer::getPlayer)
                .filter(Objects::nonNull)
                .toList();
    }

    private void updateViewers(GameSCPArena arena,
                               IReactiveProgressManager progressManager,
                               ISideTextView sideTextView,
                               ScreenReactiveProgress progress,
                               String chanceText,
                               Collection<Player> viewers) {
        var id = arena.getId();
        var viewed = progressViewers.getOrDefault(id, Set.of());
        var viewerIds = viewers.stream()
                .map(Player::getUniqueId)
                .collect(Collectors.toSet());

        var toShow = viewers.stream()
                .filter(player -> !viewed.contains(player.getUniqueId()))
                .toList();
        if (!toShow.isEmpty()) {
            progressManager.show(progress, toShow);
            sideTextView.show(sideText(chanceText), toShow);
        }

        var toRemove = viewed.stream()
                .filter(playerId -> !viewerIds.contains(playerId))
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .toList();
        if (!toRemove.isEmpty()) {
            progressManager.remove(progress, toRemove);
            toRemove.forEach(sideTextView::removeAll);
        }

        if (viewerIds.isEmpty()) {
            progressViewers.remove(id);
        } else {
            progressViewers.put(id, viewerIds);
        }
    }

    private String getTimerText(GameSCPArena arena) {
        var secondsLeft = Math.max(0, arena.getRebornData().getNextWaveTime() - System.currentTimeMillis()) / 1000;
        return "Волна возрождения через %02d:%02d".formatted(secondsLeft / 60, secondsLeft % 60);
    }

    private String getGroupDisplayName(String group) {
        return switch (group) {
            case GameClass.MTF -> "МОГ";
            case GameClass.CHAOS -> "Хаос";
            case GameClass.SCP -> "SCP";
            default -> group;
        };
    }

    private void hideVisuals(GameSCPArena arena) {
        var id = arena.getId();
        var progress = rebornProgress.remove(id);
        var viewed = progressViewers.remove(id);

        if (viewed == null || viewed.isEmpty()) return;

        var players = viewed.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .toList();
        if (players.isEmpty()) return;

        if (progress != null) {
            Wada.get().getReactiveProgressManager().remove(progress, players);
        }
        players.forEach(Wada.get().getSideTextView()::removeAll);
    }

    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        if (waitingRespawn.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {
        if (!event.isTargetPlayer()) return;
        var target = event.getTargetPlayer();
        var damage = event.getDamage();

        if (target.getRole().getGroup().equals(GameClass.SCP)) {
            increaseSCPDamageProbability(target, damage);
        }
    }

    public void onPlayerDeath(PlayerDeathEvent event) {
        var scpPlayer = event.getEntity().<SCPSessionPlayer>getBungeePlayer();
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        changeDeathProbability(arena, scpPlayer);

        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            changeTiedProbability(scpPlayer, false);
        }
    }

    private String getCounterpart(String group) {
        if (group.equals(GameClass.MTF)) return GameClass.CHAOS;
        if (group.equals(GameClass.CHAOS)) return GameClass.MTF;
        throw new IllegalArgumentException("Unknown group: " + group);
    }

    private void enforceInvariant(GameSCPArena arena) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();
        var minPercent = rebornConfig.get().getMinPercent();

        var mtfAlive = !GameUtil.getAlive(arena, GameClass.MTF).isEmpty();
        var chaosAlive = !GameUtil.getAlive(arena, GameClass.CHAOS).isEmpty();

        if (!mtfAlive && !chaosAlive) {
            probabilityMap.put(GameClass.MTF, 0D);
            probabilityMap.put(GameClass.CHAOS, 0D);
            return;
        }
        if (!mtfAlive) {
            probabilityMap.put(GameClass.MTF, 0D);
            probabilityMap.put(GameClass.CHAOS, 1.0);
            return;
        }
        if (!chaosAlive) {
            probabilityMap.put(GameClass.CHAOS, 0D);
            probabilityMap.put(GameClass.MTF, 1.0);
            return;
        }

        var mtf = probabilityMap.getOrDefault(GameClass.MTF, 0D);
        mtf = Math.max(minPercent, Math.min(1.0 - minPercent, mtf));
        probabilityMap.put(GameClass.MTF, mtf);
        probabilityMap.put(GameClass.CHAOS, 1.0 - mtf);
    }

    private void addProbability(GameSCPArena arena, String group, double probability) {
        var probabilityMap = arena.getRebornData().getProbabilityMap();
        var counterpart = getCounterpart(group);
        probabilityMap.merge(group, probability, Double::sum);
        probabilityMap.merge(counterpart, -probability, Double::sum);
        enforceInvariant(arena);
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

    private boolean changeRoleProbability(Map<String, Map<String, Double>> map,
                                          SCPSessionPlayer player,
                                          GameSCPArena arena,
                                          boolean add) {
        // Приоритет у имени роли (например scp-049-2-0), subgroup используется как фолбэк
        var role = player.getRole();
        if (changeProbability(map, role.getName(), arena, add)) return true;
        return changeProbability(map, role.getSubgroup(), arena, add);
    }

    public void changeDeathProbability(GameSCPArena arena,
                                       SCPSessionPlayer deadPlayer) {
        var rolePercent = rebornConfig.get().getRolePercent();
        if (changeRoleProbability(rolePercent, deadPlayer, arena, true)) {
            log.info("Increase death probability for arena {}, player {}, role {}",
                    arena.getData().getId(), deadPlayer.getId(), deadPlayer.getRole().getName());
        }
    }

    public void changeTiedProbability(SCPSessionPlayer tiedPlayer, boolean add) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(tiedPlayer.getId());
        var rolePercent = rebornConfig.get().getTiedPercent();
        if (changeRoleProbability(rolePercent, tiedPlayer, arena, add)) {
            log.info("Increase tied probability for arena {}, player {}, role {}",
                    arena.getData().getId(), tiedPlayer.getId(), tiedPlayer.getRole().getName());
        }
    }

    public void changeTiedEscapedProbability(SCPSessionPlayer escapedPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(escapedPlayer.getId());
        var rolePercent = rebornConfig.get().getTiedEscapedPercent();
        if (changeRoleProbability(rolePercent, escapedPlayer, arena, true)) {
            log.info("Increase escaped tied probability for arena {}, player {}, role {}",
                    arena.getData().getId(), escapedPlayer.getId(), escapedPlayer.getRole().getName());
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
        if (!isUntiedDClass(scpPlayer)) return;

        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        var rebornData = arena.getRebornData();
        if (rebornData.isReachedOffice() || rebornData.isReachedStreet()) return;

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
        if (!isUntiedDClass(scpPlayer)) return;

        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        var rebornData = arena.getRebornData();
        if (rebornData.isReachedStreet()) return;

        rebornData.setReachedStreet(true);
        // Если D-класс уже засчитали в офисах, улица добавляет лишь разницу (20% - 10%)
        var percent = rebornConfig.get().getStreetReachPercent()
                - (rebornData.isReachedOffice() ? rebornConfig.get().getOfficeReachPercent() : 0);
        if (percent > 0) {
            addProbability(arena, GameClass.CHAOS, percent);
        }
        log.info("Increase street reach probability for arena {}, player {}",
                arena.getData().getId(), scpPlayer.getId());
    }

    private boolean isUntiedDClass(SCPSessionPlayer scpPlayer) {
        return scpPlayer.isAlive()
                && "d-class".equals(scpPlayer.getRole().getName())
                && !scpPlayer.getStateMap().containsKey(PlayerState.TIED);
    }

    public boolean isWaitingRespawn(UUID playerId) {
        return waitingRespawn.contains(playerId);
    }

    public boolean canReborn(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var corpse = corpseService.getCorpse(scpPlayer.getId());
        if (corpse != null) return true;

        var group = scpPlayer.getRole().getGroup();
        var rebornData = arena.getRebornData();
        return rebornData.getProbabilityMap().getOrDefault(group, 0D) > 0;
    }

}
