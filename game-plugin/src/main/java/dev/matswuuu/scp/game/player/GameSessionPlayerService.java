package dev.matswuuu.scp.game.player;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.healthdisplay.data.HealthDisplay;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.tab.ITabService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameSessionPlayerService implements SessionPlayerService {

    SprukkitArenaController<SprukkitArena> arenaController;
    ITabService tabService;
    Wada wada;

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        var arena = arenaController.getArenaByPlayer(playerId);
        return arena == null ? null : arena.getArenaPlayer(playerId);
    }

    public void setNameTags(SCPPlayer scpPlayer, List<String> tags) {
        var playerId = scpPlayer.getId();
        var player = scpPlayer.getPlayer();
        var arena = arenaController.getArenaByPlayer(playerId);
        Assert.notNull(arena, "Arena not found");

        tabService.getTabView(playerId).getFormattedComponent(playerId).thenAccept(component -> {
            var nameProvider = wada.getNameTagManager().getEntityNameProvider();
            for (var viewerPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
                var playerGroup = scpPlayer.getRole().getGroup();
                var viewerGroup = viewerPlayer.getRole().getGroup();
                var teammateName = playerGroup.equals(viewerGroup) ?
                        SCPi18n.SCP_GAME_PLAYER_NAME_FRIEND : SCPi18n.SCP_GAME_PLAYER_NAME_ENEMY;

                var fullName = new ArrayList<>(tags);
                fullName.addFirst(teammateName);
                fullName.addFirst(component.toLegacyText());

                var name = String.join("\n", fullName.reversed());
                nameProvider.setCustomName(viewerPlayer.getPlayer(), player, name);
            }
        });
    }

}
