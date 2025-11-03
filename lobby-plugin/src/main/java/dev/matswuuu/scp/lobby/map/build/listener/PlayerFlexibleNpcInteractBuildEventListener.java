package dev.matswuuu.scp.lobby.map.build.listener;

import dev.matswuuu.scp.lobby.map.build.BuildMapService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractBuildEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    private static final String KEY = "build-server";

    BuildMapService buildMapService;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata(KEY)) return;

        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var buildProfile = gamePlayer.getBuildProfile();

        var maps = buildProfile.getMaps();
        if (maps.isEmpty()) {
            var schemeData = buildMapService.getSchemeData("classpath:///config/rooms/test-scheme.json");
            var buildMapData = buildMapService.creteMap(schemeData);
            buildProfile.getMaps().put(buildMapData.getId(), buildMapData);
            buildMapService.loadMap(gamePlayer, buildMapData);
        } else {
            var data = maps.entrySet().iterator().next().getValue();
            buildMapService.loadMap(gamePlayer, data);
        }
    }

}
