package dev.matswuuu.scp.role;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import org.bukkit.Location;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class PointRoleSpawnLocationProvider implements RoleSpawnLocationProvider {

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public Collection<Location> getSpawnLocations(GameSCPArena arena, Role role) {
        var map = arena.getGameMap();
        return map.getSpawnLocations().get(role.getSubgroup());
    }

}
