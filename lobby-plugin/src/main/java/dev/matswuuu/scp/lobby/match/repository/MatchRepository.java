package dev.matswuuu.scp.lobby.match.repository;

import dev.matswuuu.scp.plugin.match.MatchData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatchRepository extends MongoRepository<MatchData, Long> {

}
