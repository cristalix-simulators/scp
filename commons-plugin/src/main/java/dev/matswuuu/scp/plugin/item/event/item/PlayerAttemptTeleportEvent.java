package dev.matswuuu.scp.plugin.item.event.item;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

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
