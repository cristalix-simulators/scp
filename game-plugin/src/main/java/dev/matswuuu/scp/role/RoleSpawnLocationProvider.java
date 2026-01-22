package dev.matswuuu.scp.role;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import org.bukkit.Location;
import org.springframework.core.Ordered;

import java.util.Collection;

public interface RoleSpawnLocationProvider extends Ordered {

    @Override
    default int getOrder() {
        return 0;
    }

    Collection<Location> getSpawnLocations(GameSCPArena arena, Role role);

}
