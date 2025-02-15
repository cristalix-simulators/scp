package dev.matswuuu.scp.lobby.plugin.service.match;

import dev.matswuuu.scp.lobby.plugin.entity.match.MatchData;
import dev.matswuuu.scp.lobby.plugin.repository.MatchRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MatchService {

    Map<UUID, MatchData> matchMap = new HashMap<>();
    MatchRepository matchRepository;

    @Cacheable(cacheNames = "matches", key="#matchData.id")
    public Mono<MatchData> getMatch(MatchData matchData) {
        return Mono.just(matchData);
    }

    public Flux<MatchData> getMatchesById(Iterable<Long> ids) {
        return matchRepository.findAllById(ids).flatMap(this::getMatch);
    }

    @Cacheable(cacheNames = "matches", key="#matchData.id")
    public Mono<MatchData> save(MatchData matchData) {
        return matchRepository.save(matchData);
    }

    public MatchData getMatchData(UUID queueId) {
        return matchMap.get(queueId);
    }

}
