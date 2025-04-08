package dev.matswuuu.scp.lobby.plugin.item.event.item.weapon;

import dev.matswuuu.scp.lobby.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Entity;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Collection;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeExplodeEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    ThrownGrenade thrownGrenade;
    Collection<Entity> victims;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}
