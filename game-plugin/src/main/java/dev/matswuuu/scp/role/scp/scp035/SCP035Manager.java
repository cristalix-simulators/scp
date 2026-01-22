package dev.matswuuu.scp.role.scp.scp035;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.util.CollectionRandomUtils;
import dev.matswuuu.scp.role.RoleSpawnLocationProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.vignette.data.Vignette;
import gg.cristalix.wada.component.worldmarker.data.WorldMarker;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import gg.cristalix.wada.Wada;

import java.util.*;
import java.util.concurrent.TimeUnit;

@EnableConfigurationProperties(SCP035Properties.class)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP035Manager implements PlayerGameLifecycle, RoleSpawnLocationProvider {

    private static final Set<String> SPAWN_LOCATIONS_ROLES = Set.of(
            GameClass.SCP_049,
            GameClass.SCP_096,
            GameClass.SCP_106,
            GameClass.SCP_939
    );
    private static final int DAMAGE = 1;

    Map<UUID, GameSCPArena> players = new HashMap<>();
    DamageService damageService;
    Wada wada;
    SCP035Properties scp035Properties;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void damage() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            if (!scpPlayer.isAlive()) continue;

            var player = scpPlayer.getPlayer();
            var vignette = Vignette.builder()
                    .color(Palette.RED)
                    .alpha(0.86)
                    .duration(1.2)
                    .build();
            wada.getVignetteHighlighter().show(vignette, player);
            damageService.damage(player, player, DAMAGE, false);
        }
    }

    private void showMarkers(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        var duration = scp035Properties.getMarkerDuration().toSeconds();
        var markers = scp035Properties.getMarkers();
        var markerManager = wada.getWorldMarkerManager();

        for (var e : markers.entrySet()) {
            var color = e.getKey().getColor();
            var schemeIds = e.getValue();

            for (var schemeId : schemeIds) {
                var structure = arena.getGameMap().getStructure(schemeId);
                if (structure == null) {
                    log.error("No scheme with id {}", schemeId);
                    continue;
                }

                var marker = WorldMarker.builder()
                        .location(structure.getLocation())
                        .color(color)
                        .ownerName(I18nPattern.getSchemeName(schemeId))
                        .emoji("\uE0F2")
                        .timestamp(duration)
                        .hideDistanceThreshold(6)
                        .build();
                markerManager.show(marker, player);
            }
        }
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(GameClass.SCP_035)) {
                players.put(scpPlayer.getId(), arena);
                showMarkers(arena, scpPlayer);
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            players.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        players.remove(player.getId());
    }

    @Override
    public Collection<Location> getSpawnLocations(GameSCPArena arena, Role role) {
        if (!role.getSubgroup().equals(GameClass.SCP_035)) {
            return Collections.emptyList();
        }

        var map = arena.getGameMap();
        var scpPlayers = arena.<SCPSessionPlayer>getArenaPlayers().stream()
                .filter(scpPlayer -> SPAWN_LOCATIONS_ROLES.contains(scpPlayer.getRole().getSubgroup()))
                .toList();
        if (scpPlayers.isEmpty()) {
            return map.getSpawnLocations().get(GameClass.SCP_049);
        }

        var nearPlayer = CollectionRandomUtils.getRandomElement(scpPlayers);
        return map.getSpawnLocations().get(nearPlayer.getRole().getSubgroup());
    }

}
