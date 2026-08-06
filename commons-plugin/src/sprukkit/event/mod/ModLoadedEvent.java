package dev.matswuuu.sprukkit.event.mod;

import org.bukkit.entity.Player;
import org.springframework.context.ApplicationEvent;

public class ModLoadedEvent extends ApplicationEvent {

    public ModLoadedEvent(Object source) {
        super(source);
    }

    public Player getPlayer() {
        return (Player) source;
    }

}
