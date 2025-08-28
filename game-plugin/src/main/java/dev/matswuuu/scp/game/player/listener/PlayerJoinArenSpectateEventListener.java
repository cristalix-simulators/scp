package dev.matswuuu.scp.game.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.plugin.util.MetadataKey;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.util.ProfileUtil;

import java.util.List;

@Component
public class PlayerJoinArenSpectateEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SCPArena>> {

    @Override
    public void onEvent(PlayerJoinArenaEvent<SCPArena> event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        if (playerProfile.hasProperty("spectate")) {
            player.setGameMode(GameMode.SPECTATOR);
        }
    }

}
