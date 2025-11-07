package dev.matswuuu.scp.game.map.tunnel.configuration;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.plugin.map.structure.StreetStructure;
import dev.matswuuu.sprukkit.game.world.BoundingBoxProvider;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties("scp.tunnel")
@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class TunnelConfiguration {

    public static final String BOX_ID = "tunnel-reborn";

    Map<String, String> rebornRoles;
    Map<String, String> tiedRebornRoles;

    @Bean
    public BoundingBoxProvider boundingBoxProvider(SprukkitArenaController<SprukkitArena> arenaController) {
        return () -> {
            var boxes = new HashMap<String, BoundingBox>();
            for (var arena : arenaController.getActiveArenas()) {
                var scpArena = (GameSCPArena) arena;

                for (var structure : scpArena.getGameMap().getStructures(StreetStructure.class)) {
                    var boxId = "%s-%s".formatted(structure.getId(), BOX_ID);
                    boxes.put(boxId, structure.getTunnelBox());
                }
            }

            return boxes;
        };
    }

}
