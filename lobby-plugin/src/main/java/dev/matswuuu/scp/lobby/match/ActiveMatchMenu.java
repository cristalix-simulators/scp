package dev.matswuuu.scp.lobby.match;

import dev.matswuuu.scp.lobby.match.payload.OpenActiveMatchMenuPayload;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.match.MatchData;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ActiveMatchMenu {

    MatchService matchService;
    RoleService roleService;
    MessageService messageService;

    // TODO: Think about more convenient way to cache
    @NonFinal
    Set<MatchData> cacheMatches = Collections.emptySet();
    @NonFinal
    long nextMatches;

    public void open(SCPGamePlayer gamePlayer) {
        CompletableFuture<Set<MatchData>> future;

        var current = System.currentTimeMillis();
        if (nextMatches > current) {
            future = CompletableFuture.completedFuture(cacheMatches);
        } else {
            nextMatches = current + TimeUnit.MINUTES.toMillis(1);
            future = matchService.getActiveMatches();
        }

        // TODO: Refactor
        future.thenAccept(matches -> {
            cacheMatches = matches;

            if (matches.isEmpty()) {
                var payload = new OpenActiveMatchMenuPayload(Set.of());
                messageService.send(gamePlayer, SCPChannel.MATCH_MENU_OPEN, payload);
                return;
            }

            var playerIds = matches.stream()
                    .flatMap(m -> m.getPlayers().keySet().stream())
                    .toList();

            IAccountService.get().convertUuids(playerIds).thenAccept(names -> {
                var clientMatches = new HashSet<ClientMatchData>();
                matchLoop: for (var match : matches) {
                    var groups = new HashMap<String, Integer>();
                    var playerRoleMap = new HashMap<String, String>();

                    for (var playerData : match.getPlayers().values()) {
                        if (playerData.result() != null) continue;
                        if (playerData.roles().isEmpty()) continue matchLoop;

                        var roleName = playerData.roles().getLast();
                        var group = roleService.getRole(roleName).getGroup();
                        groups.merge(group, 1, Integer::sum);

                        var name = names.get(playerIds.indexOf(playerData.id()));
                        playerRoleMap.put(name, roleName);
                    }

                    var clientMatch = ClientMatchData.builder()
                            .mapData(match.getMapData())
                            .arenaId(match.getArenaId())
                            .players(match.getPlayers())
                            .warheadState(match.getWarheadState())
                            .startTime(match.getStartTime())
                            .groupMap(groups)
                            .playerRoleMap(playerRoleMap)
                            .build();
                    clientMatches.add(clientMatch);
                }

                var payload = new OpenActiveMatchMenuPayload(clientMatches);
                messageService.send(gamePlayer, SCPChannel.MATCH_MENU_OPEN, payload);
            }).exceptionally(e -> {
                e.printStackTrace();
                return null;
            });
        }).exceptionally(e -> {
            e.printStackTrace();
            return null;
        });
    }

}
