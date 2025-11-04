package dev.matswuuu.scp.game.map.warhead;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.map.GameSCPMapService;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.map.structure.warhead.WarheadActivationStructure;
import dev.matswuuu.scp.plugin.map.structure.warhead.WarheadDetonationStructure;
import dev.matswuuu.scp.game.map.warhead.configuration.WarheadConfiguration;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WarheadService implements GameLifecycle {

    private static final String ESCAPE_POINT = "scp-343-escape";

    GameSCPMapService gameMapService;
    DamageService damageService;
    GameWorldService gameWorldService;
    WarheadConfiguration warheadConfiguration;
    Wada wada;

    private boolean canInteract(SCPSessionPlayer scpPlayer) {
        return GameUtil.isHumanOr(scpPlayer, "scp-035", "scp-343");
    }

    private void activateWarhead(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        if (!canInteract(scpPlayer)) return;

        if (arena.isActivatedWarhead()) return;
        arena.setActivatedWarhead(true);

        var gameMap = arena.getGameMap();
        var worldTextManger = wada.getWorldTextManager();

        for (var structure : gameMap.getStructures(WarheadActivationStructure.class)) {
            worldTextManger.setText(structure.getWorldText(), SCPi18n.SCP_GAME_MAP_WARHEAD_ENABLED);
        }
        for (var structure : gameMap.getStructures(WarheadDetonationStructure.class)) {
            worldTextManger.setText(structure.getWorldText(), SCPi18n.SCP_GAME_MAP_WARHEAD_DETONATE);
        }
    }

    private void detonateWarhead(GameSCPArena arena) {
        // TODO: Block doors

        log.info("Detonating warhead for arena {}", arena.getData().getId());

        var killingZones = warheadConfiguration.getKillingZones();
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var player = scpPlayer.getPlayer();
            var structure = gameMapService.getStructure(player);
            assert structure != null;
            if (!killingZones.contains(structure.getScheme().getZone())) continue;

            if (scpPlayer.getRole().getName().equals("scp-343")) {
                var escapeLoc = gameWorldService.getUniquePointLocation(ESCAPE_POINT);
                player.teleport(escapeLoc);
                continue;
            }

            damageService.damage(player, null, 100_000, true);
        }
    }

    private void prepareDetonation(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        if (!canInteract(scpPlayer)) return;

        if (!arena.isActivatedWarhead()) return;
        if (arena.getWarheadDetonation() > 0) return;

        var detonationTime = System.currentTimeMillis() +
                warheadConfiguration.getDetonationDuration().toMillis();
        arena.setWarheadDetonation(detonationTime);

        var gameMap = arena.getGameMap();
        var structures = gameMap.getStructures(WarheadDetonationStructure.class);
        var worldTextManger = wada.getWorldTextManager();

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

    @Override
    public void initialize(GameSCPArena arena) {
        var gameMap = arena.getGameMap();
        var worldTextManger = wada.getWorldTextManager();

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
                            activateWarhead(GamePlayerUtil.getGamePlayer(player), (GameSCPArena) structure.getArena()))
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
                            prepareDetonation(GamePlayerUtil.getGamePlayer(player), (GameSCPArena) structure.getArena()))
                    .build();
            structure.setWorldText(worldText);
            worldTextManger.add(worldText);
        }
    }

}
