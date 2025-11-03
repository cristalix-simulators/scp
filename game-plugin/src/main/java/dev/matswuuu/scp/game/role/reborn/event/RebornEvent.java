package dev.matswuuu.scp.game.role.reborn.event;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RebornEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    GameSCPArena arena;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
