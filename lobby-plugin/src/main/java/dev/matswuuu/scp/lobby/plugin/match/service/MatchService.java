package dev.matswuuu.scp.lobby.plugin.match.service;

import dev.matswuuu.scp.lobby.plugin.match.repository.MatchRepository;
import dev.matswuuu.scp.plugin.entity.match.MatchData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MatchService {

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

}
