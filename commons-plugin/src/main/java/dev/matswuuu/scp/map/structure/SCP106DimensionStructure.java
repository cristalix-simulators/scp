package dev.matswuuu.scp.map.structure;

import dev.matswuuu.scp.map.scheme.SCP106DimensionScheme;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCP106DimensionStructure extends MapStructure<SCP106DimensionScheme> {

    Location spawnLocation;
    Map<String, List<Location>> escapeLocations = Collections.emptyMap();

    @Override
    protected void init() {
        super.init();

        var spawn = getScheme().getSpawn();
        if (spawn != null) {
            this.spawnLocation = spawn.getLocation(this);
        }

        this.escapeLocations = getScheme().getEscapePoints().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(point -> point.getLocation(this)).toList()));
    }

    public boolean contains(Location location) {
        if (!getWorld().equals(location.getWorld())) return false;
        return location.toVector().isInAABB(getMinLoc().toVector(), getMaxLoc().toVector());
    }

    public List<Location> getEscapeLocations(String zone) {
        var locations = escapeLocations.get(zone);
        if (locations == null) {
            locations = escapeLocations.get(zone.replace("zone-", ""));
        }
        return locations == null ? Collections.emptyList() : locations;
    }

    public List<Location> getAllEscapeLocations() {
        return escapeLocations.values().stream()
                .flatMap(List::stream)
                .toList();
    }

}
