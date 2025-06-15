package dev.matswuuu.scp.lobby.match.service;

import dev.matswuuu.scp.lobby.match.repository.MatchRepository;
import dev.matswuuu.scp.plugin.entity.match.MatchData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

//@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MatchService {

    MatchRepository matchRepository;

    // todo: use https://github.com/qaware/collection-cacheable-for-spring
    @Cacheable(cacheNames = "matches")
    public List<MatchData> getMatchesById(Iterable<Long> ids) {
        return matchRepository.findAllById(ids);
    }

    @Cacheable(cacheNames = "matches", key="#matchData.id")
    public MatchData save(MatchData matchData) {
        return matchRepository.save(matchData);
    }

}
