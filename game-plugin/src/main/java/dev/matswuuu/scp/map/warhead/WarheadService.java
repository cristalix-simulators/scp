package dev.matswuuu.scp.map.warhead;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.map.structure.StreetStructure;
import dev.matswuuu.scp.map.structure.warhead.WarheadActivationStructure;
import dev.matswuuu.scp.map.structure.warhead.WarheadDetonationStructure;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.world.WorldPoint;
import org.bukkit.Location;
import ru.cristalix.core.i18n.I18n;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class WarheadService implements GameLifecycle {

    private static final Set<String> UNDERGROUND_ZONES = Set.of("light", "hard", "office");

    private final DamageService damageService;
    private final DoorService doorService;
    private final ConfigSupplier<MapConfig> mapConfig;
    private final ElevatorService elevatorService;

    public WarheadService(DamageService damageService,
                          DoorService doorService,
                          ConfigSupplier<MapConfig> mapConfig,
                          ElevatorService elevatorService) {
        this.damageService = damageService;
        this.doorService = doorService;
        this.mapConfig = mapConfig;
        this.elevatorService = elevatorService;
    }

    private boolean canInteract(SCPSessionPlayer scpPlayer) {
        return GameUtil.isHumanOr(scpPlayer, "scp-035", "scp-343");
    }

    private void activateWarhead(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        if (!canInteract(scpPlayer)) return;

        markActivated(arena);
    }

    private void markActivated(GameSCPArena arena) {
        if (arena.isActivatedWarhead()) return;
        arena.setActivatedWarhead(true);
        updateWarheadWorldTexts(arena);
    }

    private void updateWarheadWorldTexts(GameSCPArena arena) {
        var gameMap = arena.getGameMap();
        var worldTextManger = Wada.get().getWorldTextManager();

        for (var structure : gameMap.getStructures(WarheadActivationStructure.class)) {
            worldTextManger.setText(structure.getWorldText(), SCPi18n.SCP_GAME_MAP_WARHEAD_ENABLED);
        }
        for (var structure : gameMap.getStructures(WarheadDetonationStructure.class)) {
            worldTextManger.setText(structure.getWorldText(), SCPi18n.SCP_GAME_MAP_WARHEAD_DETONATE);
        }
    }

    private void detonateWarhead(GameSCPArena arena) {
        if (arena.isWarheadDetonated()) return;
        arena.setWarheadDetonated(true);

        log.info("Detonating warhead for arena {}", arena.getData().getId());

        elevatorService.lockElevators(arena, UNDERGROUND_ZONES);

        var killingZones = mapConfig.get().getWarhead().getKillingZones();
        for (String killingZone : killingZones) {
            for (SCPSessionPlayer scpPlayer : arena.getPlayers(killingZone)) {
                var player = scpPlayer.getPlayer();

                if (scpPlayer.getRole().getName().equals("scp-343")) {
                    GameMap gameMap = arena.getGameMap();
                    StreetStructure street = gameMap.getStructure("street");
                    Location escapeLoc = street.getWarheadEscapeLoc();
                    player.teleport(escapeLoc);
                    continue;
                }

                damageService.damage(player, null, 100_000, true);
            }
        }
    }

    private void prepareDetonation(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        if (!canInteract(scpPlayer)) return;

        scheduleDetonation(arena);
    }

    private void scheduleDetonation(GameSCPArena arena) {
        if (arena.isEnded() || arena.getWarheadDetonation() > 0) return;

        markActivated(arena);

        var detonationTime = System.currentTimeMillis() +
                mapConfig.get().getWarhead().getDetonationDuration().toMillis();
        arena.setWarheadDetonation(detonationTime);

        var gameMap = arena.getGameMap();
        var structures = gameMap.getStructures(WarheadDetonationStructure.class);
        var worldTextManger = Wada.get().getWorldTextManager();

        for (String zone : UNDERGROUND_ZONES) {
            doorService.openAndBan(arena, zone);
        }

        arena.getContext().every(20, task -> {
            var current = System.currentTimeMillis();
            var left = detonationTime - current;
            if (left <= 0) {
                task.cancel();
                detonateWarhead(arena);
            } else {
                var seconds = left / 1000;
                var text = I18n.of(SCPi18n.SCP_GAME_MAP_WARHEAD_TIME_LEFT, seconds);
                for (var structure : structures) {
                    worldTextManger.setText(structure.getWorldText(), text);
                }
            }
        });
    }

    private void scheduleAutoDetonation(GameSCPArena arena) {
        var warheadConfig = mapConfig.get().getWarhead();
        var autoStartTime = warheadConfig.getAutoStartTime();
        if (autoStartTime == null || autoStartTime.isZero()) return;

        var delay = autoStartTime.toMillis()
                - warheadConfig.getDetonationDuration().toMillis();
        var ticks = Math.max(0, delay / 50);

        arena.getContext().after((int) ticks, _ -> {
            if (arena.isEnded() || arena.getWarheadDetonation() > 0) return;

            log.info("Auto-launching warhead for arena {}", arena.getData().getId());
            scheduleDetonation(arena);
        });
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var gameMap = arena.getGameMap();
        var worldTextManger = Wada.get().getWorldTextManager();

        scheduleAutoDetonation(arena);

        var activationStructures = gameMap.getStructures(WarheadActivationStructure.class);
        for (var structure : activationStructures) {
            var worldText = WorldText.builder()
                    .location(structure.getScreenLocation())
                    .text(SCPi18n.SCP_GAME_MAP_WARHEAD_ENABLE)
                    .lookAtPlayer(false, false)
                    .backgroundColor(Palette.WHITE_0)
                    .renderDistance(32)
                    .scale(1.4)
                    .onPlayerInteract((player, _, _) ->
                            activateWarhead(player.getBungeePlayer(), (GameSCPArena) structure.getArena()))
                    .build();
            structure.setWorldText(worldText);
            worldTextManger.add(worldText);
        }

        var detonationStructures = gameMap.getStructures(WarheadDetonationStructure.class);
        for (var structure : detonationStructures) {
            var worldText = WorldText.builder()
                    .location(structure.getScreenLocation())
                    .text(SCPi18n.SCP_GAME_MAP_WARHEAD_DISABLED)
                    .lookAtPlayer(false, false)
                    .backgroundColor(Palette.WHITE_0)
                    .renderDistance(32)
                    .scale(1.4)
                    .onPlayerInteract((player, _, _) ->
                            prepareDetonation(player.getBungeePlayer(), (GameSCPArena) structure.getArena()))
                    .build();
            structure.setWorldText(worldText);
            worldTextManger.add(worldText);
        }
    }

}
