package dev.matswuuu.scp.player;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.item.SCPNBT;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.Validate;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.tab.ITabService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameSessionPlayerService implements SessionPlayerService {

    private final IArenaController<IArena> arenaController;
    private final ITabService tabService;

    public GameSessionPlayerService(IArenaController<IArena> arenaController,
                                    ITabService tabService) {
        this.arenaController = arenaController;
        this.tabService = tabService;
    }

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(playerId);
        return arena == null
                ? null : arena.getPlayersMap().get(playerId).getBungeePlayer();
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
            var nameProvider = Wada.get().getNameTagManager().getEntityNameProvider();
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
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(viewer.getId());
        Validate.notNull(arena, "Arena not found");

        for (var target : arena.getSCPPlayers()) {
            updateTag(viewer, target);
        }
    }

    @Override
    public void updateTagsOf(SCPPlayer target) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(target.getId());
        Validate.notNull(arena, "Arena not found");

        for (var viewer : arena.getSCPPlayers()) {
            updateTag(viewer, target);
        }
    }

    @Override
    public void setNameTags(SCPPlayer scpPlayer, List<String> tags) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        Validate.notNull(arena, "Arena not found");

        scpPlayer.setTags(tags);
        for (var viewerPlayer : arena.getSCPPlayers()) {
            updateTag(viewerPlayer, scpPlayer);
        }
    }

}
