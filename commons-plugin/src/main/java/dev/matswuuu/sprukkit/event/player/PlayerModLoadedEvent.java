package dev.matswuuu.sprukkit.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerModLoadedEvent extends PlayerEvent {

    private static final HandlerList handlers = new HandlerList();

    String namespace;

    public PlayerModLoadedEvent(Player who, String namespace) {
        super(who);
        this.namespace = namespace;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
