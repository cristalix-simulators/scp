package dev.matswuuu.scp.role.scp.scp035;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.util.CollectionRandomUtils;
import dev.matswuuu.scp.role.RoleSpawnLocationProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.vignette.data.Vignette;
import gg.cristalix.wada.component.worldmarker.data.WorldMarker;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import gg.cristalix.wada.Wada;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP035Manager implements PlayerGameLifecycle, RoleSpawnLocationProvider {

    DamageService damageService;
    ConfigSupplier<SCP035Properties> scp035Config;

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    public void damage(Set<UUID> uuids) {
        var props = scp035Config.get();
        for (var playerId : uuids) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue;
            SCPSessionPlayer scpPlayer = player.getBungeePlayer();
            if (!scpPlayer.isAlive()) continue;

            var vignette = Vignette.builder()
                    .color(Palette.RED)
                    .alpha(props.getVignetteAlpha())
                    .duration(props.getVignetteDurationSeconds())
                    .build();
            Wada.get().getVignetteHighlighter().show(vignette, player);
            damageService.damage(player, player, props.getDamage(), false);
        }
    }

    private void showMarkers(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        var scp035Properties = scp035Config.get();
        var duration = scp035Properties.getMarkerDuration().toSeconds();
        var markers = scp035Properties.getMarkers();
        var markerManager = Wada.get().getWorldMarkerManager();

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
                        .hideDistanceThreshold(scp035Properties.getMarkerHideDistance())
                        .build();
                markerManager.show(marker, player);
            }
        }
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var scp035 = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(GameClass.SCP_035))
                .toList();
        var uuids = scp035.stream().map(SCPSessionPlayer::getId).collect(Collectors.toSet());
        scp035.forEach(scpPlayer -> showMarkers(arena, scpPlayer));
        arena.getContext().every(scp035Config.get().getUpdateIntervalTicks(), _ -> damage(uuids));
    }

    @Override
    public Collection<Location> getSpawnLocations(GameSCPArena arena, Role role) {
        if (!role.getSubgroup().equals(GameClass.SCP_035)) {
            return Collections.emptyList();
        }

        var map = arena.getGameMap();
        var spawnLocationsRoles = scp035Config.get().getSpawnLocationsRoles();
        var scpPlayers = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> spawnLocationsRoles.contains(scpPlayer.getRole().getSubgroup()))
                .toList();
        if (scpPlayers.isEmpty()) {
            return map.getSpawnLocations().get(GameClass.SCP_049);
        }

        var nearPlayer = CollectionRandomUtils.getRandomElement(scpPlayers);
        return map.getSpawnLocations().get(nearPlayer.getRole().getSubgroup());
    }

}
