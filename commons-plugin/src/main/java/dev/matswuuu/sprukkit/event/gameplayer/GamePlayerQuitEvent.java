package dev.matswuuu.sprukkit.event.gameplayer;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.bukkit.event.HandlerList;

/**
 * Вызывается, когда игрок выходит с сервера
 */
public class GamePlayerQuitEvent<T extends GamePlayer> extends GamePlayerEvent<T>  {
    
    public static final HandlerList handlers = new HandlerList();

    public GamePlayerQuitEvent(T gamePlayer) {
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
