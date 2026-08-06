package dev.matswuuu.sprukkit.multiarena.event.arena;

import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaTerminateEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    SprukkitArena arena;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
