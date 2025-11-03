package dev.matswuuu.scp.game.arena.configuration;

import com.google.common.reflect.TypeToken;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.map.GameSCPMapService;
import dev.matswuuu.scp.plugin.util.MetadataKey;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.multiarena.ArenaCreator;
import ru.cristalix.core.multiarena.ArenaData;

import java.util.Map;
import java.util.UUID;

@ConfigurationProperties("scp.map")
@Configuration
@Slf4j
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPArenaConfiguration {

    @NotBlank
    String defaultMap;

    @SuppressWarnings("UnstableApiUsage")
    public Map<UUID, Map<String, String>> getPlayerMetadata(ArenaData arenaData) {
        var settings = arenaData.getInfo().getSettings();
        return GlobalSerializers.fromJson(settings.get("playerMetadata"),
                new TypeToken<Map<UUID, Map<String, String>>>(){}.getType());
    }

    @Bean
    public ArenaCreator<SprukkitArena> arenaCreator(AbstractSpringPlugin plugin,
                                                    @Lazy GameSCPMapService mapService) {
        return arenaData -> {
            var metadata = arenaData.getMetadata();

            String mapPath;
            if (metadata.has("mapPath")) {
                mapPath = metadata.get("mapPath").getAsString();
            } else {
                var playerMetadata = getPlayerMetadata(arenaData);
                var playerMap = playerMetadata.entrySet().stream()
                        .filter(e -> e.getValue().containsKey(MetadataKey.CHOSEN_MAP))
                        .findFirst()
                        .orElse(null);
                if (playerMap != null) {
                    var playerId = playerMap.getKey();
                    mapPath = playerMap.getValue().get(MetadataKey.CHOSEN_MAP);
                    log.info("Using chosen map {} from {}", mapPath, playerId);
                } else {
                    log.warn("Map path is not set, using default: {}", defaultMap);
                    mapPath = defaultMap;
                }
            }

            var mapConfig = mapService.getGameMap(mapPath);
            return new GameSCPArena(arenaData, plugin, mapConfig);
        };
    }

}
