package dev.matswuuu.sprukkit.event.gameplayer;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.bukkit.event.HandlerList;

/**
 * Вызывается, когда данные игрока загрузились или
 * после того, как новый игрок был создан
 */
public class GamePlayerInitializeEvent<T extends GamePlayer> extends GamePlayerEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public GamePlayerInitializeEvent(T gamePlayer) {
        super(gamePlayer);
        setGamePlayerInitialize(true);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
