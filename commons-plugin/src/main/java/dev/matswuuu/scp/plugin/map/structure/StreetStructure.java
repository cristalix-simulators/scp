package dev.matswuuu.scp.plugin.map.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.plugin.map.annotation.MetadataValue;
import dev.matswuuu.scp.plugin.map.scheme.ItemHolderScheme;
import dev.matswuuu.scp.plugin.map.scheme.StreetScheme;
import dev.matswuuu.scp.plugin.util.HashUtil;
import dev.matswuuu.sprukkit.util.WorldUtil;
import dev.matswuuu.sprukkit.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import gg.cristalix.wada.component.structure.data.Structure;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.springframework.validation.annotation.Validated;

@Validated
@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StreetStructure extends MapStructure<StreetScheme> {

    BoundingBox tunnelBox;

    @Override
    protected void init() {
        super.init();

        var pivot = scheme.getPivot();
        var face = getFace();

        var tunnelBox = scheme.getRebornTunnelBox();
        var pos1 = WorldUtil.rotateXZ(tunnelBox.pos1(), pivot, face).add(pos);
        var pos2 = WorldUtil.rotateXZ(tunnelBox.pos2(), pivot, face).add(pos);
        this.tunnelBox = new AxisAlignedBB(getWorld(), pos1, pos2);
    }
}
