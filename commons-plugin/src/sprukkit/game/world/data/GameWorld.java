package dev.matswuuu.sprukkit.game.world.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.World;
import ru.cristalix.core.build.BuildWorldState;
import ru.cristalix.core.map.LoadedMap;
import ru.cristalix.core.util.UtilV3;

/**
 * Загруженная карта
 */
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class GameWorld {

    public static final String WORLD_SPAWN_KEY = "world-spawn";

    String name;
    World world;
    BuildWorldState buildWorldState;

    @NonFinal
    Location spawnLocation;

    public GameWorld(String name, LoadedMap<World> map) {
        this.name = name;
        this.world = map.getWorld();
        this.buildWorldState = map.getBuildWorldState();

        setSpawnLocation();
    }

    protected void setSpawnLocation() {
        var points = buildWorldState.getPoints();
        if (points.containsKey(WORLD_SPAWN_KEY)) {
            var point = points.get(WORLD_SPAWN_KEY).getFirst();
            var tag = point.getTag().split(" ");
            spawnLocation = UtilV3.toLocation(point.getV3(), world);
            if (tag.length > 0) spawnLocation.setYaw(Float.parseFloat(tag[0]));
            if (tag.length > 1) spawnLocation.setPitch(Float.parseFloat(tag[1]));
        } else {
            spawnLocation = world.getSpawnLocation();
        }

        spawnLocation = spawnLocation.toBlockLocation().subtract(0.5, 0, 0.5);
    }

}