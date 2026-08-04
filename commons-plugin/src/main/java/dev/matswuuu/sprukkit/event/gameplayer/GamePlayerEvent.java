package dev.matswuuu.sprukkit.event.gameplayer;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.player.PlayerEvent;
import org.springframework.core.ResolvableType;
import org.springframework.core.ResolvableTypeProvider;
import org.springframework.lang.Nullable;

@Accessors(chain = true)
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class GamePlayerEvent<T extends GamePlayer> extends PlayerEvent implements ResolvableTypeProvider {

    @GenericField
    T gamePlayer;

    @Setter
    @NonFinal
    boolean gamePlayerInitialize;

    public GamePlayerEvent(T gamePlayer) {
        super(gamePlayer == null ? null : gamePlayer.getPlayer());
        this.gamePlayer = gamePlayer;
    }

    @Nullable
    @Override
    public ResolvableType getResolvableType() {
        return ResolvableType.forClassWithGenerics(
                getClass(),
                ResolvableType.forInstance(gamePlayer)
        );
    }

}
