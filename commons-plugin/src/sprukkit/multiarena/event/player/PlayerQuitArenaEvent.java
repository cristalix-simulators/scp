package dev.matswuuu.sprukkit.multiarena.event.player;

import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerQuitArenaEvent<T extends SprukkitArena> extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    T arena;

    public PlayerQuitArenaEvent(Player who, T arena) {
        super(who);
        this.arena = arena;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
