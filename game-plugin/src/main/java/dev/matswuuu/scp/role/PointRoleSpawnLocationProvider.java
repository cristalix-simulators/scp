package dev.matswuuu.scp.role;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.role.configuration.Role;
import org.bukkit.Location;

import java.util.Collection;

public class PointRoleSpawnLocationProvider implements RoleSpawnLocationProvider {

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    @Override
    public Collection<Location> getSpawnLocations(GameSCPArena arena, Role role) {
        var map = arena.getGameMap();
        return map.getSpawnLocations().get(role.getSubgroup());
    }

}
