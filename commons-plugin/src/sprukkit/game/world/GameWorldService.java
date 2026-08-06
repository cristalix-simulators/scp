package dev.matswuuu.sprukkit.game.world;

import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import dev.matswuuu.sprukkit.util.boundingbox.CylinderBB;
import dev.matswuuu.sprukkit.util.boundingbox.PolygonBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.math.NumberUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.build.models.Point;
import ru.cristalix.core.formatting.Color;
import ru.cristalix.core.math.V3;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Lazy, @Autowired})
public class GameWorldService {

    GameWorldMap gameWorlds;

    public GameWorld getGameWorld(String name) {
        return gameWorlds.get(name);
    }

    public GameWorld getGameWorld(World world) {
        var worldName = world.getName();
        return gameWorlds.get(worldName);
    }

    public GameWorld getGameWorld(int worldHash) {
        return gameWorlds.get(worldHash);
    }

    @SuppressWarnings("unchecked")
    private <T extends List<?>> T getList(T list) {
        return list == null ? (T) List.of() : list;
    }

    @SuppressWarnings("unchecked")
    private <T extends Set<?>> T getSet(T set) {
        return set == null ? (T) Set.of() : set;
    }

    public Set<Author> getAuthors(GameWorld gameWorld) {
        return getSet(gameWorld.getBuildWorldState().getAuthors());
    }

    public List<Point> getPoints(GameWorld gameWorld, String name) {
        return getList(gameWorld.getBuildWorldState().getPoints().get(name));
    }

    public Point getPoint(GameWorld gameWorld, String name) {
        return getPoints(gameWorld, name).getFirst();
    }

    public V3 getNextSpawn(GameWorld gameWorld, Color color) {
        return gameWorld.getBuildWorldState().getNextSpawn(color);
    }

    public List<V3> getItems(GameWorld gameWorld, String itemName) {
        return getList(gameWorld.getBuildWorldState().getItems().get(itemName));
    }

    public IZone getZone(GameWorld gameWorld, String name) {
        return gameWorld.getBuildWorldState().getZones().get(name);
    }

    public Box getBox(GameWorld gameWorld, String name) {
        return (Box) getZone(gameWorld, name);
    }

    public Schematic getSchematic(GameWorld gameWorld, String name) {
        return (Schematic) getZone(gameWorld, name);
    }

    public Sphere getSphere(GameWorld gameWorld, String name) {
        return (Sphere) getZone(gameWorld, name);
    }

    public Cylinder getCylinder(GameWorld gameWorld, String name) {
        return (Cylinder) getZone(gameWorld, name);
    }

    public Polygon getPolygon(GameWorld gameWorld, String name) {
        return (Polygon) getZone(gameWorld, name);
    }

    public Location getPointLocation(GameWorld gameWorld, String name) {
        return getLocation(gameWorld.getWorld(), getPoint(gameWorld, name));
    }

    /**
     * Ищет указанную точку во всех мирах
     * @param name Имя точки
     * @return Location этой точки или null, если она не была найдена
     */
    public Location getUniquePointLocation(String name) {
        for (var gameWorld : gameWorlds.values()) {
            var points = getPoints(gameWorld, name);
            if (points.isEmpty()) continue;
            return getLocation(gameWorld.getWorld(), points.getFirst());
        }

        return null;
    }

    /**
     * Ищет указанную точку во всех мирах
     * @param name Имя точки
     * @return Point этой точки или null, если она не была найдена
     */
    public Point getUniquePoint(String name) {
        for (var gameWorld : gameWorlds.values()) {
            var points = getPoints(gameWorld, name);
            if (!points.isEmpty()) return points.getFirst();
        }

        return null;
    }

    /**
     * Ищет указанную точку во всех мирах
     * @param path Путь, по которому будет искаться точка.
     *             Например, "leaderboard.playTime"
     * @return Location этой точки или null, если она не была найдена
     */
    public Location getUniquePointLocation(String[] path) {
        var pointName = path[0];

        for (var gameWorld : gameWorlds.values()) {
            var points = getPoints(gameWorld, pointName);
            if (points.isEmpty()) continue;

            var point = points.stream()
                    .filter(p -> {
                        var pointTag = p.getTag().split(" ");
                        for (int i = 1; i < path.length; i++)
                            if (!path[i].equals(pointTag[i - 1])) return false;
                        return true;
                    })
                    .findFirst()
                    .orElse(null);
            if (point == null) continue;

            return getLocation(gameWorld.getWorld(), point);
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends IZone> T getUniqueZone(String name) {
        for (var gameWorld : gameWorlds.values()) {
            var zone = getZone(gameWorld, name);
            if (zone != null) return (T) zone;
        }

        return null;
    }

    /**
     * Ищет BoundingBox во всех мирах по имени
     * @param name Имя BoundingBox
     * @return BoundingBox или null
     */
    @SuppressWarnings("unchecked")
    public <T extends BoundingBox> T getUniqueBoundingBox(String name) {
        for (var gameWorld : gameWorlds.values()) {
            var zone = getZone(gameWorld, name);
            if (zone == null) continue;

            var aabb = switch (zone.getZoneType()) {
                case BOX -> new AxisAlignedBB(gameWorld.getWorld(), (Box) zone);
                case CYLINDER -> new CylinderBB(gameWorld.getWorld(), (Cylinder) zone);
                case POLYGON -> new PolygonBB(gameWorld.getWorld(), (Polygon) zone);
                default -> throw new UnsupportedOperationException("Unsupported zone: " + zone.getClass());
            };

            return (T) aabb;
        }

        return null;
    }

    /**
     * @param name Имя точки
     * @return Map из Point и GameWorld
     */
    public Map<Point, GameWorld> getAllPoints(String name) {
        var points = new HashMap<Point, GameWorld>();
        for (var gameWorld : gameWorlds.values())
            points.putAll(getPoints(gameWorld, name).stream().collect(
                    Collectors.toMap(p -> p, _ -> gameWorld)));

        return points;
    }

    /**
     * @param tag Тэг точки {@link Point#getTag()}
     * @return Массив из yaw и pitch. Всегда состоит из
     * 2 элементов. Дефолтное значение - 0
     */
    public float[] getYawAndPitch(String tag) {
        var list = new ArrayList<Float>();

        for (var t : tag.split(" ")) {
            if (NumberUtils.isNumber(t)) list.add(Float.parseFloat(t));
        }

        if (list.isEmpty()) return new float[]{0, 0};
        else if (list.size() == 1) return new float[]{list.getFirst(), 0};
        else return new float[]{list.getFirst(), list.get(2)};
    }

    private float getNumber(String[] tag, int index) {
        if (tag.length - 1 < index) return 0;
        var string = tag[index];
        return NumberUtils.isNumber(string) ? Float.parseFloat(string) : 0;
    }

    public Location getLocation(World world, Point point) {
        var tag = point.getTag().split(" ");
        var v3 = point.getV3();

        var x = v3.getX() + getNumber(tag, 0);
        var y = v3.getY() + getNumber(tag, 1);
        var z = v3.getZ() + getNumber(tag, 2);
        var yaw = getNumber(tag, 3);
        var pitch = getNumber(tag, 4);

        return new Location(world, x, y, z, yaw, pitch);
    }

    /**
     * Телепортирует игрока в мир на точку "spawn".
     * Устанавливает yaw и pitch, если они указаны на
     * самой точке
     * @param player Игрок
     * @param gameWorld Мир
     */
    public void teleportToSpawn(Player player, GameWorld gameWorld) {
        var spawnPoint = getPoints(gameWorld, "spawn").getFirst();
        var v3 = spawnPoint.getV3();
        var axes = spawnPoint.getTag().split(" ");
        var yaw = axes.length > 0 ? Float.parseFloat(axes[0]) : 0;
        var pitch = axes.length > 1 ? Float.parseFloat(axes[1]) : 0;
        var spawnLocation = new Location(gameWorld.getWorld(),
                v3.getX(), v3.getY(), v3.getZ(), yaw, pitch).toCenterLocation();

        player.teleport(spawnLocation);
    }

    /**
     * Телепортирует игрока в мир на точку "spawn".
     * Устанавливает yaw и pitch, если они указаны на
     * самой точке
     * @param player Игрок
     * @param gameWorldName Название мира
     */
    public void teleportToSpawn(Player player, String gameWorldName) {
        teleportToSpawn(player, getGameWorld(gameWorldName));
    }

    public String getUniqueKey(Location location) {
        Validate.notNull(location, "location cannot be null");
        var gameWorld = getGameWorld(location.getWorld());
        if (gameWorld == null) return null;
        var worldName = gameWorld.getName();
        var x = location.getX();
        var y = location.getY();
        var z = location.getZ();
        var yaw = location.getYaw();
        var pitch = location.getPitch();
        return "%s:%s:%s:%s:%s:%s".formatted(worldName, x, y, z, yaw, pitch);
    }

    public String getUniqueKey(Block block) {
        Validate.notNull(block, "Block cannot be null");
        return getUniqueKey(block.getLocation());
    }

    public Location locationFromUniqueKey(String uniqueKey) {
        Validate.notNull(uniqueKey, "unique key cannot be null");
        var parts = uniqueKey.split(":");
        Validate.state(parts.length >= 4, "Invalid key: " + uniqueKey);

        var world = getGameWorld(parts[0]).getWorld();
        var x = Double.parseDouble(parts[1]);
        var y = Double.parseDouble(parts[2]);
        var z = Double.parseDouble(parts[3]);
        var yaw = parts.length > 4 ? Float.parseFloat(parts[4]) : 0;
        var pitch = parts.length > 5 ? Float.parseFloat(parts[5]) : 0;
        return new Location(world, x, y, z, yaw, pitch);
    }

    public Block blockFromUniqueKey(String uniqueKey) {
        Validate.notNull(uniqueKey, "unique key cannot be null");
        return locationFromUniqueKey(uniqueKey).getBlock();
    }

}
