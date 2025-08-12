package dev.matswuuu.scp.game.map.configuration.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.game.map.configuration.structure.door.DoorStructure;
import dev.matswuuu.scp.game.map.configuration.structure.door.ElevatorStructure;
import dev.matswuuu.scp.game.map.configuration.structure.warhead.WarheadActivationStructure;
import dev.matswuuu.scp.game.map.configuration.structure.warhead.WarheadDetonationStructure;
import dev.matswuuu.scp.game.util.HashUtil;
import dev.matswuuu.sprukkit.util.WorldUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        defaultImpl = MapStructure.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = MapStructure.class, name = "default"),
        @JsonSubTypes.Type(value = DoorStructure.class, name = "door"),
        @JsonSubTypes.Type(value = ElevatorStructure.class, name = "elevator"),
        @JsonSubTypes.Type(value = ContainerStructure.class, name = "container"),
        @JsonSubTypes.Type(value = ItemHolderStructure.class, name = "item-holder"),
        @JsonSubTypes.Type(value = SCP914Structure.class, name = "scp-914"),
        @JsonSubTypes.Type(value = WarheadActivationStructure.class, name = "warhead-activation"),
        @JsonSubTypes.Type(value = WarheadDetonationStructure.class, name = "warhead-detonation")
})
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class MapStructure<T extends MapScheme> {

    @JsonIgnore
    UUID id = UUID.randomUUID();

    @NotBlank
    String schemeId;
    @NotNull
    Vector pos;
    @Max(360)
    @Min(0)
    int rotation;

    @JsonIgnore
    @NonFinal
    SCPArena arena;
    @JsonIgnore
    @NonFinal
    T scheme;

    protected void init() {

    }

    @SuppressWarnings("unchecked")
    public void init(MapScheme scheme, SCPArena arena) {
        this.scheme = (T) scheme;
        this.arena = arena;
        init();
    }

    public T getScheme() {
        return Objects.requireNonNull(scheme, "Scheme is not loaded");
    }

    public World getWorld() {
        return arena.getGameWorld().getWorld();
    }

    public Location getLocation() {
        return WorldUtil.getLocation(getWorld(), pos, getFace());
    }

    public float getYaw() {
        return WorldUtil.normalizeYaw(rotation);
    }

    public BlockFace getFace() {
        return WorldUtil.getYawDirection(getYaw());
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
