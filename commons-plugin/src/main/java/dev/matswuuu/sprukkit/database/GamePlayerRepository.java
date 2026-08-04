package dev.matswuuu.sprukkit.database;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GamePlayerRepository<T extends GamePlayer> {

    <S extends T> Mono<S> save(S gamePlayer);

    Mono<T> findById(UUID playerId);

}
