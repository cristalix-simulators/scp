package dev.matswuuu.scp.plugin.map.scheme;

import dev.matswuuu.scp.plugin.map.annotation.StructureType;
import dev.matswuuu.scp.plugin.map.structure.StreetStructure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

@StructureType(StreetStructure.class)
@Validated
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
