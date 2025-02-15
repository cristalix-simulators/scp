package dev.matswuuu.scp.lobby.plugin.service.role;

import dev.matswuuu.scp.lobby.plugin.entity.player.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.configuration.match.MatchConfiguration;
import dev.matswuuu.scp.lobby.plugin.configuration.role.Role;
import dev.matswuuu.scp.lobby.plugin.configuration.role.RoleConfiguration;
import dev.matswuuu.scp.lobby.plugin.service.match.MatchService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RoleService {

    MatchService matchService;
    RoleConfiguration roleConfiguration;
    MatchConfiguration matchConfiguration;

    public Role getRole(String name) {
        return roleConfiguration.getRoles().stream()
                .filter(role -> role.name().equals(name))
                .findFirst()
                .orElse(null);
    }

    private Role getUnplayedRole(SCPGamePlayer gamePlayer) {
        var roleData = gamePlayer.getRoleData();

    }

    public Role getRole(SCPGamePlayer gamePlayer) {
        var ids = gamePlayer.getMatches();


//        var ids = gamePlayer.getMatches();
//        var to = Math.min(ids.size() - 1, matchConfiguration.getLast());
//        var last = ids.subList(0, to);
//
//        var playerId = gamePlayer.getId();
//        matchService.getMatchesById(last)
//                .collectList()
//                .subscribe(matches -> {
//                    var playedRoles = new HashMap<String, Integer>();
//
//                    for (var match : matches) {
//                        var playerData = match.getPlayers().get(playerId);
//                        var role = getRole(playerData.getRoles().getLast());
//                        if (role != null) playedRoles.merge(role.group(), 1, Integer::sum);
//                    }
//        });
    }

}
