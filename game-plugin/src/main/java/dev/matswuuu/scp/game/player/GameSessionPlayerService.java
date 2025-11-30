package dev.matswuuu.scp.game.player;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import gg.cristalix.wada.Wada;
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

    private boolean isEnemy(SCPPlayer player, SCPPlayer target) {
        var playerGroup = player.getMetadata(SCPNBT.CAMOUFLAGE_ROLE, player.getRole()).getGroup();
        var targetGroup = target.getMetadata(SCPNBT.CAMOUFLAGE_ROLE, target.getRole()).getGroup();
        return !playerGroup.equals(targetGroup);
    }

    private void updateTag(SCPPlayer viewer, SCPPlayer target) {
        if (viewer == target) return;

        var playerId = target.getId();
        tabService.getTabView(playerId).getFormattedComponent(playerId).thenAccept(component -> {
            var nameProvider = wada.getNameTagManager().getEntityNameProvider();
            System.out.println(isEnemy(viewer, target));
            var teammateName = isEnemy(viewer, target) ?
                    SCPi18n.SCP_GAME_PLAYER_NAME_ENEMY : SCPi18n.SCP_GAME_PLAYER_NAME_FRIEND;

            var fullName = new ArrayList<>(target.getTags());
            fullName.addFirst(teammateName);
            fullName.addFirst(component.toLegacyText());

            var name = String.join("\n", fullName.reversed());
            nameProvider.setCustomName(viewer.getPlayer(), target.getPlayer(), name);
        });
    }

    @Override
    public void updateTagsFor(SCPPlayer viewer) {
        var arena = arenaController.getArenaByPlayer(viewer.getId());
        Assert.notNull(arena, "Arena not found");

        for (var target : arena.<SCPSessionPlayer>getArenaPlayers()) {
            updateTag(viewer, target);
        }
    }

    @Override
    public void updateTagsOf(SCPPlayer target) {
        var arena = arenaController.getArenaByPlayer(target.getId());
        Assert.notNull(arena, "Arena not found");

        for (var viewer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            updateTag(viewer, target);
        }
    }

    @Override
    public void setNameTags(SCPPlayer scpPlayer, List<String> tags) {
        var arena = arenaController.getArenaByPlayer(scpPlayer.getId());
        Assert.notNull(arena, "Arena not found");

        scpPlayer.setTags(tags);
        for (var viewerPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            updateTag(viewerPlayer, scpPlayer);
        }
    }

}
