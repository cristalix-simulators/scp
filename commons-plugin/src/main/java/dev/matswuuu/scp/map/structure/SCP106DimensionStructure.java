package dev.matswuuu.scp.map.structure;

import dev.matswuuu.scp.map.scheme.SCP106DimensionScheme;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Setter
@Getter
public class SCP106DimensionStructure extends MapStructure<SCP106DimensionScheme> {

    private Location spawnLocation;
    private List<Location> portalInputLocations = Collections.emptyList();

    @Override
    protected void init() {
        super.init();

        var spawn = getScheme().getSpawn();
        if (spawn != null) {
            this.spawnLocation = spawn.getLocation(this);
        }

        this.portalInputLocations = getScheme().getPortalInputs().stream()
                .map(point -> point.getLocation(this))
                .toList();
    }

    public boolean contains(Location location) {
        if (!getWorld().equals(location.getWorld())) return false;
        return location.toVector().isInAABB(getMinLoc().toVector(), getMaxLoc().toVector());
    }

    public List<Location> getEscapeLocations(GameMap gameMap, String zone) {
        var zoneName = zone.replace("zone-", "");
        var scheme = getScheme();
        if (scheme.getEscapePoints().isEmpty()) return Collections.emptyList();

        var locations = new ArrayList<Location>();
        for (var structure : gameMap.getStructures()) {
            var points = scheme.getEscapePoints().get(structure.getSchemeId());
            if (points == null) continue;
            if (!structure.getScheme().getZone().equals(zoneName)) continue;
            for (var point : points) {
                locations.add(point.getLocation(structure));
            }
        }
        return locations;
    }

    public List<Location> getAllPortalInputLocations() {
        return portalInputLocations;
    }

}
