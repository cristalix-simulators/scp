package dev.matswuuu.scp.lobby.plugin.entity.player;

import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.multiarena.entity.player.SessionGamePlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPGamePlayer extends SessionGamePlayer {

    List<Long> matches = new ArrayList<>();
    /**
     * Key - название роли
     */
    Map<String, RoleData> roleDataMap = new HashMap<>();
    Set<String> roles = new HashSet<>();

    public SCPGamePlayer(UUID id) {
        super(id);
    }

}
