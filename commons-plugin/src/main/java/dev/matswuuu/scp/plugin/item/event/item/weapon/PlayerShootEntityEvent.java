package dev.matswuuu.scp.plugin.item.event.item.weapon;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerShootEntityEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    SCPPlayer gamePlayer;
    LivingEntity target;
    ItemStack gun;

    @Setter
    @NonFinal
    private double damage = -1;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}
