package dev.matswuuu.sprukkit.multiarena.event.arena;

import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.data.arena.ArenaProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.cristalix.core.multiarena.ArenaInfo;

import java.util.Collection;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class ArenaStartCreationEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    Collection<UUID> players;
    ArenaInfo arenaInfo;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }


}
