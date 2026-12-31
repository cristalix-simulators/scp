package dev.matswuuu.scp.map.structure;

import dev.matswuuu.scp.map.scheme.StreetScheme;
import dev.matswuuu.scp.util.WorldUtil;
import dev.matswuuu.world.zone.Cube;
import dev.matswuuu.world.zone.WorldZone;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

@Setter
@Getter
public class StreetStructure extends MapStructure<StreetScheme> {

    private WorldZone tunnelBox;
    private Location warheadEscapeLoc;

    @Override
    protected void init() {
        super.init();

        var pivot = scheme.getPivot();
        var face = getFace();

        var tunnelBox = scheme.getRebornTunnelBox();
        var loc1 = WorldUtil.getLocation(getWorld(), WorldUtil.rotateXZ(tunnelBox.pos1(), pivot, face).add(pos));
        var loc2 = WorldUtil.getLocation(getWorld(), WorldUtil.rotateXZ(tunnelBox.pos2(), pivot, face).add(pos));
        this.tunnelBox = new Cube("tunnel", "", loc1, loc2);

        this.warheadEscapeLoc = WorldUtil.getLocation(getWorld(), WorldUtil.rotateXZ(scheme.getWarheadEscapePos(), pivot, face).add(pos));
    }
}
