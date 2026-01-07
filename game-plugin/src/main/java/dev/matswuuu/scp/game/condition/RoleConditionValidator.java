package dev.matswuuu.scp.game.condition;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.condition.Condition;
import dev.matswuuu.scp.plugin.condition.RoleCondition;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;

@Component
public class RoleConditionValidator implements ConditionValidator<RoleCondition> {

    @Override
    public Class<RoleCondition> getConditionClass() {
        return RoleCondition.class;
    }

    @Override
    public boolean match(RoleCondition condition, GameSCPArena arena) {
        var roleName = condition.getRoleName();
        var present = condition.isPresent();

        var roles = new HashSet<String>();
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var role = scpPlayer.getRole();
            roles.add(role.getName());
        }

        return present == roles.contains(roleName);
    }

}
