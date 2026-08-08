package dev.matswuuu.scp.map;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.multiarena.configuration.LobbyConfig;
import dev.matswuuu.world.BaseWorld;
import dev.matswuuu.world.zone.WorldZone;
import org.bukkit.entity.Player;

public class SpeedZoneService {

    private final BaseWorld map;
    private final ConfigSupplier<LobbyConfig> lobbyConfig;
    private final WorldZone noSpeedZone;

    public SpeedZoneService(BaseWorld map, ConfigSupplier<LobbyConfig> lobbyConfig) {
        this.map = map;
        this.lobbyConfig = lobbyConfig;
        this.noSpeedZone = map.requireZone("no-speed");
    }

    public void tick() {
        float speed = Math.clamp(lobbyConfig.get().getSpeed(), 0, 1);
        for (Player player : map.getWorld().getPlayers()) {
            player.setWalkSpeed(noSpeedZone.contains(player) ? 0.2F : speed);
        }
    }

}
