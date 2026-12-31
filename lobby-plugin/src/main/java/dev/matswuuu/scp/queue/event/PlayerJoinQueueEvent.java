package dev.matswuuu.scp.queue.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerJoinQueueEvent extends PlayerEvent implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    Map<String, String> transferMetadata = new HashMap<>();
    String arenaName;
    String arenaType;

    @NonFinal
    boolean cancelled;

    public PlayerJoinQueueEvent(Player who, String arenaName, String arenaType) {
        super(who);
        this.arenaName = arenaName;
        this.arenaType = arenaType;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
