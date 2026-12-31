package dev.matswuuu.scp.queue.event;

import dev.matswuuu.multiarena.data.queue.QueueData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerLeaveQueueEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    QueueData queueProperties;

    public PlayerLeaveQueueEvent(Player who, QueueData queueProperties) {
        super(who);
        this.queueProperties = queueProperties;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
