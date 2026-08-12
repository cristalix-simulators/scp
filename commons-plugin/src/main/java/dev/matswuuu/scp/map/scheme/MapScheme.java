package dev.matswuuu.scp.map.scheme;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.map.Anchor;
import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.scheme.door.DoorScheme;
import dev.matswuuu.scp.map.scheme.door.ElevatorScheme;
import dev.matswuuu.scp.map.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.map.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.util.Pos;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.Validate;
import org.bukkit.util.Vector;

import java.util.*;

@StructureType(MapStructure.class)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        defaultImpl = MapScheme.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = MapScheme.class, name = MapScheme.TYPE),
        @JsonSubTypes.Type(value = SCP106DimensionScheme.class, name = SCP106DimensionScheme.TYPE),
        @JsonSubTypes.Type(value = DoorScheme.class, name = DoorScheme.TYPE),
        @JsonSubTypes.Type(value = ElevatorScheme.class, name = ElevatorScheme.TYPE),
        @JsonSubTypes.Type(value = ContainerScheme.class, name = ContainerScheme.TYPE),
        @JsonSubTypes.Type(value = ItemHolderScheme.class, name = ItemHolderScheme.TYPE),
        @JsonSubTypes.Type(value = SCP914Scheme.class, name = SCP914Scheme.TYPE),
        @JsonSubTypes.Type(value = WarheadActivationScheme.class, name = WarheadActivationScheme.TYPE),
        @JsonSubTypes.Type(value = WarheadDetonationScheme.class, name = WarheadDetonationScheme.TYPE),
        @JsonSubTypes.Type(value = StreetScheme.class, name = StreetScheme.TYPE)
})
@Getter
@Setter
public class MapScheme {

    public static final String TYPE = "default";

    // Set from key
    protected String id;

    @NotNull
    protected Vector pos1;
    @NotNull
    protected Vector pos2;
    @NotNull
    protected Vector pivot;
    @NotEmpty
    @NotNull
    protected Set<Anchor> anchors;
    protected String color;

    @NotEmpty
    protected String zone;

    @NotNull
    protected Map<String, List<SpawnPoint>> spawnPoints = Collections.emptyMap();
    @NotNull
    protected Set<MapItem> items = Collections.emptySet();
    @NotNull
    protected Set<MapStructure<?>> presetStructures = Collections.emptySet();

    protected boolean allowIntersection;
    protected boolean emptyBlocks;

    // Utils fields that are used only for serialization
    protected Set<Pos> occupiedBlocks = new HashSet<>();
    protected List<String> metadataFields = new ArrayList<>();

    public void setOccupiedBlocks(Set<Pos> occupiedBlocks) {
        this.occupiedBlocks.addAll(occupiedBlocks);
    }

    // Serialization getter
    public Set<Pos> getOccupiedBlocks() {
        if (!emptyBlocks) {
            Validate.notEmpty(occupiedBlocks, "Occupied blocks are not loaded");
        }
        return occupiedBlocks;
    }

    public void setMetadataFields(List<String> metadataFields) {
        this.metadataFields.addAll(metadataFields);
    }

    public String getObjectType() {
        return TYPE;
    }

}
