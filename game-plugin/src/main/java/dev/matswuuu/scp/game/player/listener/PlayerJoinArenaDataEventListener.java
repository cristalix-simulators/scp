package dev.matswuuu.scp.game.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.util.ProfileUtil;

import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinArenaDataEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SCPArena>> {

    RoleService roleService;
    CosmeticsService cosmeticsService;

    private void setRole(SCPSessionPlayer scpPlayer, PlayerProfile profile) {
        var chosenRole = ProfileUtil.getProperties(profile, "scp.chosenRole");
        if (chosenRole == null) {
            var jsonRoles = ProfileUtil.getProperties(profile, "scp.roles");
            var roles = GlobalSerializers.<List<String>>fromJson(
                    jsonRoles, new TypeReference<List<String >>() {}.getType());
            scpPlayer.setAvailableRoles(roles);
        } else {
            scpPlayer.setRole(roleService.getRole(chosenRole));
        }
    }

    private void setCosmetics(SCPSessionPlayer scpPlayer, PlayerProfile profile) {
        var json = ProfileUtil.getProperties(profile, "scp.cosmetics");
        Map<CosmeticsType, String> cosmetics = GlobalSerializers.fromJson(json,
                new TypeToken<Map<CosmeticsType, String>>() {}.getType());
        scpPlayer.setCosmetics(cosmetics);

        for (var itemName : cosmetics.values()) {
            cosmeticsService.equipItem(scpPlayer, itemName);
        }
    }

    @Override
    public void onEvent(PlayerJoinArenaEvent<SCPArena> event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        var arena = event.getArena();
        var scpPlayer = arena.<SCPSessionPlayer>getArenaPlayer(player.getUniqueId());

        setRole(scpPlayer, playerProfile);
        setCosmetics(scpPlayer, playerProfile);
    }

}
