package dev.matswuuu.scp.lobby.plugin.player.repository;

import dev.matswuuu.scp.lobby.plugin.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.mongodb.GamePlayerReactiveRepository;
import org.springframework.stereotype.Repository;

@Repository("gamePlayerReactiveRepositoryImpl")
public interface SCPGamePlayerReactiveRepository extends GamePlayerReactiveRepository<SCPGamePlayer> {

    @Override
    default Class<SCPGamePlayer> getGamePlayerClass() {
        return SCPGamePlayer.class;
    }

}
