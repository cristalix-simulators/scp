package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.StreetStructure;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.util.Vector;

@StructureType(StreetStructure.class)
@Getter
@Setter
public class StreetScheme extends MapScheme {

    public static final String TYPE = "street";

    private RebornTunnelBox rebornTunnelBox;
    private Vector warheadEscapePos;

    public record RebornTunnelBox(Vector pos1, Vector pos2) {

    }

}
