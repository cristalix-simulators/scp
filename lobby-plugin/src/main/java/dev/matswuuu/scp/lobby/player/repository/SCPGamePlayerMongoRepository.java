package dev.matswuuu.scp.lobby.player.repository;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import java.util.UUID;

public interface SCPGamePlayerMongoRepository extends
        ReactiveMongoRepository<SCPGamePlayer, UUID>, GamePlayerRepository<SCPGamePlayer> {

}
