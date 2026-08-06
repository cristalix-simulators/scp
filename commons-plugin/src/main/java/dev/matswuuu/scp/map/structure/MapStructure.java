package dev.matswuuu.scp.map.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.arena.SCPArena;
import dev.matswuuu.scp.map.scheme.*;
import dev.matswuuu.scp.map.scheme.SCP106DimensionScheme;
import dev.matswuuu.scp.map.scheme.door.DoorScheme;
import dev.matswuuu.scp.map.scheme.door.ElevatorScheme;
import dev.matswuuu.scp.map.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.map.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.map.structure.door.DoorStructure;
import dev.matswuuu.scp.map.structure.door.ElevatorStructure;
import dev.matswuuu.scp.map.structure.warhead.WarheadActivationStructure;
import dev.matswuuu.scp.map.structure.warhead.WarheadDetonationStructure;
import dev.matswuuu.scp.util.HashUtil;
import dev.matswuuu.scp.util.WorldUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Objects;
import java.util.UUID;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        defaultImpl = MapStructure.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = MapStructure.class, name = MapScheme.TYPE),
        @JsonSubTypes.Type(value = SCP106DimensionStructure.class, name = SCP106DimensionScheme.TYPE),
        @JsonSubTypes.Type(value = DoorStructure.class, name = DoorScheme.TYPE),
        @JsonSubTypes.Type(value = ElevatorStructure.class, name = ElevatorScheme.TYPE),
        @JsonSubTypes.Type(value = ContainerStructure.class, name = ContainerScheme.TYPE),
        @JsonSubTypes.Type(value = ItemHolderStructure.class, name = ItemHolderScheme.TYPE),
        @JsonSubTypes.Type(value = SCP914Structure.class, name = SCP914Scheme.TYPE),
        @JsonSubTypes.Type(value = WarheadActivationStructure.class, name = WarheadActivationScheme.TYPE),
        @JsonSubTypes.Type(value = WarheadDetonationStructure.class, name = WarheadDetonationScheme.TYPE),
        @JsonSubTypes.Type(value = StreetStructure.class, name = StreetScheme.TYPE)
})
@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class MapStructure<T extends MapScheme> {

    @JsonIgnore
    final UUID id = UUID.randomUUID();

    @NotBlank
    String schemeId;
    @NotNull
    Vector pos;

    int rotation;

    @JsonIgnore
    SCPArena arena;
    @JsonIgnore
    T scheme;
    @JsonIgnore
    Location minLoc;
    @JsonIgnore
    Location maxLoc;

    protected void init() {
        var location = getLocation();
        var direction = WorldUtil.getYawDirection(location.getYaw());
        var pivot = scheme.getPivot();
        var loc1 = location.clone().add(WorldUtil.rotateXZ(scheme.getPos1(), pivot, direction));
        var loc2 = location.clone().add(WorldUtil.rotateXZ(scheme.getPos2(), pivot, direction));
        this.minLoc = WorldUtil.getMin(loc1, loc2);
        this.maxLoc = WorldUtil.getMax(loc1, loc2);
    }

    @SuppressWarnings("unchecked")
    public final void init(MapScheme scheme, SCPArena arena) {
        this.scheme = (T) scheme;
        this.arena = arena;
        init();
    }

    public T getScheme() {
        return Objects.requireNonNull(scheme, "Scheme is not loaded");
    }

    public World getWorld() {
        return arena.getMap().getWorld();
    }

    public Location getLocation() {
        return WorldUtil.getLocation(getWorld(), pos, getFace());
    }

    public float getYaw() {
        return WorldUtil.normalizeYaw(rotation);
    }

    public BlockFace getFace() {
        return WorldUtil.getYawDirection(getYaw()).getOppositeFace();
    }

    /**
     * Коллекция хэшей, по которым можно получить структуру
     * в {@link GameMap#getStructure(int)}
     */
    public IntSet getHashes() {
        var hash = HashUtil.getHash(getLocation().getBlock());
        return IntOpenHashSet.of(hash);
    }

}
