package dev.matswuuu.scp.lobby.plugin.player.data;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.multiarena.player.SessionGamePlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document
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
