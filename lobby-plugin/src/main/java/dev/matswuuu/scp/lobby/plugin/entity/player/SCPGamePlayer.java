package dev.matswuuu.scp.lobby.plugin.entity.player;

import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import lombok.Value;

import java.util.*;

@Value
public class SCPGamePlayer extends GamePlayer {

    List<Long> matches = new ArrayList<>();
    /**
     * key - название роли
     */
    Map<String, RoleData> roleData = new HashMap<>();
    Set<String> roles = new HashSet<>();

}
