package dev.matswuuu.scp.lobby.plugin.match.repository;

import dev.matswuuu.scp.plugin.entity.match.MatchData;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface MatchRepository extends ReactiveMongoRepository<MatchData, Long> {

}
