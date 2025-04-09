package dev.matswuuu.scp.lobby.plugin.item.event.item.weapon;

import dev.matswuuu.scp.lobby.plugin.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerShootEntityEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    SCPGamePlayer gamePlayer;
    LivingEntity target;
    ItemStack gun;

    @Setter
    @NonFinal
    double damage = -1;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}
