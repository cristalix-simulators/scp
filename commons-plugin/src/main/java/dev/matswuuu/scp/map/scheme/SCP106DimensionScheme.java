package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.SCP106DimensionStructure;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@StructureType(SCP106DimensionStructure.class)
@Getter
@Setter
public class SCP106DimensionScheme extends MapScheme {

    public static final String TYPE = "scp106-dimension";

    @Nullable
    private SpawnPoint spawn;

    /**
     * Portal inputs inside the pocket dimension. Coordinates are relative to the dimension structure.
     * A player standing near one of these points gets a chance to escape the dimension.
     */
    @NotNull
    private List<SpawnPoint> portalInputs = Collections.emptyList();

    /**
     * Escape outputs per game zone, keyed by the scheme id of an anchor structure placed in the game map
     * (e.g. hard-crossroads-2, light-crossroads-1, office-crossroads-1, street). Points are relative to
     * that scheme and used as teleport destinations when a player escapes the dimension. The zone is
     * derived from the anchor structure's scheme zone.
     */
    @NotNull
    private Map<String, Set<SpawnPoint>> escapePoints = Collections.emptyMap();

}
