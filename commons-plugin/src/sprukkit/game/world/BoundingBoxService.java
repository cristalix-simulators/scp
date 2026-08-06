package dev.matswuuu.sprukkit.game.world;

import dev.matswuuu.sprukkit.game.world.event.PlayerIntersectionBoundingBoxEvent;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoundingBoxService {

    Set<UUID> currentIntersectingPlayers = new HashSet<>();
    GamePlayerService gamePlayerService;
    Set<BoundingBoxProvider> providers;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void checkIntersection() {
        var gamePlayers = gamePlayerService.getOnlineGamePlayers();
        for (var provider : providers) {
            for (var e : provider.getBoundingBoxes().entrySet()) {
                var id = e.getKey();
                var boundingBox = e.getValue();

                for (var gamePlayer : gamePlayers) {
                    var playerId = gamePlayer.getId();
                    var player = gamePlayer.getPlayer();
                    var intersect = boundingBox.contains(player.getLocation());
                    if (intersect && !currentIntersectingPlayers.contains(playerId)) {
                        currentIntersectingPlayers.add(playerId);
                        new PlayerIntersectionBoundingBoxEvent(player, id, boundingBox,
                                PlayerIntersectionBoundingBoxEvent.State.JOIN).callEvent();
                    } else if (!intersect && currentIntersectingPlayers.contains(playerId)) {
                        currentIntersectingPlayers.remove(playerId);
                        new PlayerIntersectionBoundingBoxEvent(player, id, boundingBox,
                                PlayerIntersectionBoundingBoxEvent.State.LEAVE).callEvent();
                    }
                }
            }
        }
    }

}
