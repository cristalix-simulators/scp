package dev.matswuuu.scp.item.event.item.weapon;

import dev.matswuuu.scp.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerShootEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    SCPPlayer gamePlayer;
    ItemStack gun;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}
