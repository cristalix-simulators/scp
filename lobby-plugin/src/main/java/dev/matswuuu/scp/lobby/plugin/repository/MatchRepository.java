package dev.matswuuu.scp.lobby.plugin.repository;

import dev.matswuuu.scp.lobby.plugin.entity.match.MatchData;
import dev.matswuuu.scp.lobby.plugin.entity.match.MatchPlayerData;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

// todo: add cache
@Repository
public interface MatchRepository extends ReactiveMongoRepository<MatchData, Long> {

}
