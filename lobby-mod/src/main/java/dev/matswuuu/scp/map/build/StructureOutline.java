package dev.matswuuu.scp.map.build;

import dev.matswuuu.scp.util.Pos;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Builder;
import lombok.Value;
import lombok.val;

import java.util.Collection;
import java.util.UUID;

@Builder
@Value
public class StructureOutline {

    UUID uuid;
    String key;
    Color color;
    Collection<Pos> locations;

    public void serialize(ModTransfer transfer) {
        transfer.writeUUID(uuid);
        transfer.writeString(key);
        transfer.writeColor(color);

        transfer.writeInt(locations.size());
        for (val location : locations) {
            transfer.writeInt(location.getX());
            transfer.writeInt(location.getY());
            transfer.writeInt(location.getZ());
        }
    }

}