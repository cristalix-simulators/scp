package dev.matswuuu.scp.lobby.match.repository;

import dev.matswuuu.scp.plugin.match.MatchData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatchRepository extends ReactiveMongoRepository<MatchData, Long> {

}
