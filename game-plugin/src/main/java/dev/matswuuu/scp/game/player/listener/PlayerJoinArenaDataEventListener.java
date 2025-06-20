package dev.matswuuu.scp.game.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.ProfileUtil;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinArenaDataEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SCPArena>> {

    RoleService roleService;

    private void setRole(SCPSessionPlayer scpPlayer, PlayerProfile profile) {
        var roleName = ProfileUtil.getProperties(profile, "scp.role");
        var role = roleService.getRole(roleName);
        if (role == null) roleService.getRole("d-class"); // todo: remove
        scpPlayer.setRole(role);
    }

    @Override
    public void onEvent(PlayerJoinArenaEvent<SCPArena> event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        var arena = event.getArena();
        var scpPlayer = arena.<SCPSessionPlayer>getArenaPlayer(player.getUniqueId());

        setRole(scpPlayer, playerProfile);
    }

}
