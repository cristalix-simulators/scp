package dev.matswuuu.scp.role;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.role.configuration.Role;
import org.bukkit.Location;

import java.util.Collection;

public interface RoleSpawnLocationProvider {

    default int getOrder() {
        return 0;
    }

    Collection<Location> getSpawnLocations(GameSCPArena arena, Role role);

}
