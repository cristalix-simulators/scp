package dev.matswuuu.sprukkit.multiarena.arena;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public abstract class ArenaPlayer extends GamePlayer {

    public ArenaPlayer(UUID id) {
        super(id);
    }

}
