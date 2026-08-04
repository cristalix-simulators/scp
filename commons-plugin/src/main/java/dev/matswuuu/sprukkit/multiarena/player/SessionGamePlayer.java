package dev.matswuuu.sprukkit.multiarena.player;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SessionGamePlayer extends GamePlayer {

    long unbanTime;

    public SessionGamePlayer(UUID id) {
        super(id);
    }

}
