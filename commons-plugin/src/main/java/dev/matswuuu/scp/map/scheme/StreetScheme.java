package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.StreetStructure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.util.Vector;

@StructureType(StreetStructure.class)
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StreetScheme extends MapScheme {

    public static final String TYPE = "street";

    RebornTunnelBox rebornTunnelBox;

    public record RebornTunnelBox(Vector pos1, Vector pos2) {

    }

}
