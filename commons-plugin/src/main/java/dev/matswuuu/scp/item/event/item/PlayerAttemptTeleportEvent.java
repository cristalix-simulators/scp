package dev.matswuuu.scp.item.event.item;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PlayerAttemptTeleportEvent extends PlayerTeleportEvent implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    public PlayerAttemptTeleportEvent(Player player, Location from, Location to) {
        super(player, from, to);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}
