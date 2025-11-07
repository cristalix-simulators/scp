package dev.matswuuu.scp.plugin.map.scheme;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.plugin.map.Anchor;
import dev.matswuuu.scp.plugin.map.annotation.StructureType;
import dev.matswuuu.scp.plugin.map.scheme.door.DoorScheme;
import dev.matswuuu.scp.plugin.map.scheme.door.ElevatorScheme;
import dev.matswuuu.scp.plugin.map.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.plugin.map.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.scp.plugin.map.structure.StreetStructure;
import dev.matswuuu.scp.util.Pos;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.util.Vector;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@StructureType(MapStructure.class)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        defaultImpl = MapScheme.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = MapScheme.class, name = MapScheme.TYPE),
        @JsonSubTypes.Type(value = DoorScheme.class, name = DoorScheme.TYPE),
        @JsonSubTypes.Type(value = ElevatorScheme.class, name = ElevatorScheme.TYPE),
        @JsonSubTypes.Type(value = ContainerScheme.class, name = ContainerScheme.TYPE),
        @JsonSubTypes.Type(value = ItemHolderScheme.class, name = ItemHolderScheme.TYPE),
        @JsonSubTypes.Type(value = SCP914Scheme.class, name = SCP914Scheme.TYPE),
        @JsonSubTypes.Type(value = WarheadActivationScheme.class, name = WarheadActivationScheme.TYPE),
        @JsonSubTypes.Type(value = WarheadDetonationScheme.class, name = WarheadDetonationScheme.TYPE),
        @JsonSubTypes.Type(value = StreetScheme.class, name = StreetScheme.TYPE)
})
@Jacksonized
@Validated
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class MapScheme {

    public static final String TYPE = "default";

    // Set from key
    @Setter
    @NonFinal
    String id;

    @NotNull
    Vector pos1;
    @NotNull
    Vector pos2;
    @NotNull
    Vector pivot;
    @NotEmpty
    @NotNull
    Set<Anchor> anchors;

    @NotEmpty
    String zone;

    @Builder.Default
    @NotNull
    Map<String, List<SpawnPoint>> spawnPoints = Collections.emptyMap();
    @Builder.Default
    @NotNull
    Set<MapItem> items = Collections.emptySet();
    @Builder.Default
    @NotNull
    Set<MapStructure<?>> presetStructures = Collections.emptySet();

    boolean allowIntersection;

    // Utils fields that are used only for serialization
    Set<Pos> occupiedBlocks = new HashSet<>();
    List<String> metadataFields = new ArrayList<>();

    public void setOccupiedBlocks(Set<Pos> occupiedBlocks) {
        this.occupiedBlocks.addAll(occupiedBlocks);
    }

    // Serialization getter
    public Set<Pos> getOccupiedBlocks() {
        Assert.notEmpty(occupiedBlocks, "Occupied blocks are not loaded");
        return occupiedBlocks;
    }

    public void setMetadataFields(List<String> metadataFields) {
        this.metadataFields.addAll(metadataFields);
    }

    public String getObjectType() {
        return TYPE;
    }

}
