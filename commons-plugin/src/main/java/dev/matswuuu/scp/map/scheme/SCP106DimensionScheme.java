package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.SCP106DimensionStructure;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@StructureType(SCP106DimensionStructure.class)
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP106DimensionScheme extends MapScheme {

    public static final String TYPE = "scp106-dimension";

    @Builder.Default
    @Nullable
    SpawnPoint spawn = null;

    @Builder.Default
    Map<String, List<SpawnPoint>> escapePoints = Collections.emptyMap();

}
