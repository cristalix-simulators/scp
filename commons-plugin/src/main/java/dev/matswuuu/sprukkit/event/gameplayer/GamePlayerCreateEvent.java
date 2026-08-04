package dev.matswuuu.sprukkit.event.gameplayer;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.bukkit.event.HandlerList;

/**
 * Вызывается, если игрок зашел в первый раз
 */
public class GamePlayerCreateEvent<T extends GamePlayer> extends GamePlayerEvent<T>  {

    public static final HandlerList handlers = new HandlerList();

    public GamePlayerCreateEvent(T gamePlayer) {
        super(gamePlayer);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
