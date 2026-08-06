package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.SCP106DimensionStructure;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@StructureType(SCP106DimensionStructure.class)
@Getter
@Setter
public class SCP106DimensionScheme extends MapScheme {

    public static final String TYPE = "scp106-dimension";

    @Nullable
    private SpawnPoint spawn;

    private Map<String, List<SpawnPoint>> escapePoints = Collections.emptyMap();

}
