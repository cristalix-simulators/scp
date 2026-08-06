package dev.matswuuu.scp.condition;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.player.SCPSessionPlayer;

import java.util.HashSet;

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
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            var role = scpPlayer.getRole();
            roles.add(role.getName());
        }

        return present == roles.contains(roleName);
    }

}
