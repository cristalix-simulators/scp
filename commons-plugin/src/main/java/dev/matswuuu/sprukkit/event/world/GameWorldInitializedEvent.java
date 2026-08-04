package dev.matswuuu.sprukkit.event.world;

import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameWorldInitializedEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    GameWorld gameWorld;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
