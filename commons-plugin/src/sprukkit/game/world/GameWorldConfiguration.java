package dev.matswuuu.sprukkit.game.world;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.event.world.GameWorldInitializedEvent;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.game.world.data.GameWorldGroup;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.map.BukkitWorldLoader;
import ru.cristalix.core.map.IMapService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@ConfigurationProperties("game.world")
@Configuration
@Slf4j
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GameWorldConfiguration {

    List<GameWorldGroup> groups;
    Set<String> uniqueBoundingBoxes;

    @PostConstruct
    public void init() {
        PaperConfig.enableWorldSave = false;
    }

    /**
     * Загружает все карты, указанные в game.world.groups
     * @return Map из загруженных карт с их именами
     */
    @Bean
    public GameWorldMap gameWorlds(IMapService mapService) {
        var worldMap = new GameWorldMap();
        if (groups == null) return worldMap;

        for (var group : groups) {
            var type = group.type();
            var maps = group.maps();

            for (var mapName : maps) {
                var data = mapService.getLatestMapByGameTypeAndMapName(type, mapName).orElse(null);
                if (data == null) {
                    log.error("No map found for {}:{}", type, mapName);
                    continue;
                }

                var id = data.get_id().replace(type + "_", "");
                var loadedMap = mapService.loadMap(
                        data.getLatest(), BukkitWorldLoader.INSTANCE).join();
                var gameWorld = new GameWorld(id, loadedMap);
                new GameWorldInitializedEvent(gameWorld).callEvent();

                worldMap.add(gameWorld);
            }
        }

        return worldMap;
    }

    /**
     * @return Все BoundingBox, указанные в game.world.uniqueBoundingBoxes
     */
    @Bean
    public Map<String, BoundingBox> uniqueBoundingBoxes(GameWorldService gameWorldService) {
        if (uniqueBoundingBoxes == null) return new HashMap<>();
        return uniqueBoundingBoxes.stream()
                .collect(Collectors.toMap(v -> v, gameWorldService::getUniqueBoundingBox));
    }

}
