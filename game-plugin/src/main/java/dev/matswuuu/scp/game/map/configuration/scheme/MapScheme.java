package dev.matswuuu.scp.game.map.configuration.scheme;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.Anchor;
import dev.matswuuu.scp.game.map.configuration.scheme.door.DoorScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.door.ElevatorScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.scp.game.map.configuration.structure.door.DoorStructure;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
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
        @JsonSubTypes.Type(value = MapScheme.class, name = "default"),
        @JsonSubTypes.Type(value = DoorScheme.class, name = "door"),
        @JsonSubTypes.Type(value = ElevatorScheme.class, name = "elevator"),
        @JsonSubTypes.Type(value = ContainerScheme.class, name = "container"),
        @JsonSubTypes.Type(value = ItemHolderScheme.class, name = "item-holder"),
        @JsonSubTypes.Type(value = SCP914Scheme.class, name = "scp-914"),
        @JsonSubTypes.Type(value = WarheadActivationScheme.class, name = "warhead-activation"),
        @JsonSubTypes.Type(value = WarheadDetonationScheme.class, name = "warhead-detonation")
})
@Jacksonized
@Validated
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class MapScheme {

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
    Set<MapItem> items = Set.of();
    @Builder.Default
    @NotNull
    Set<MapStructure<?>> presetStructures = Collections.emptySet();

    boolean allowIntersection;

    // Utils fields that are used only for serialization
    Set<Vector> occupiedBlocks = new HashSet<>();
    List<String> metadataFields = new ArrayList<>();

    public void setOccupiedBlocks(Set<Vector> occupiedBlocks) {
        this.occupiedBlocks.addAll(occupiedBlocks);
    }

    // Serialization getter
    public Set<Vector> getOccupiedBlocks() {
        Assert.notEmpty(occupiedBlocks, "Occupied blocks are not loaded");
        return occupiedBlocks;
    }

    public void setMetadataFields(List<String> metadataFields) {
        this.metadataFields.addAll(metadataFields);
    }

}
