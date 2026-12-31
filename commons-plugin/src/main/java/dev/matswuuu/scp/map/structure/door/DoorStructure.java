package dev.matswuuu.scp.map.structure.door;

import dev.matswuuu.scp.map.PermissionedObject;
import dev.matswuuu.scp.map.annotation.MetadataValue;
import dev.matswuuu.scp.map.scheme.door.DoorScheme;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

@Setter
@Getter
public class DoorStructure extends AbstractDoorStructure<DoorScheme> implements PermissionedObject {

    @MetadataValue
    private int accessLevel;
    /**
     * Delay before the door closes itself after opening, {@link Duration#ZERO} means it stays open
     */
    @MetadataValue
    private Duration autoCloseDelay = Duration.ZERO;
    /**
     * Doors sharing the same non-blank id toggle together
     */
    @MetadataValue
    private String linkId;

    @Override
    public int getAccessLevel() {
        return accessLevel;
    }

    @Override
    public IntSet getHashes() {
        var stream = scheme.getButtons().stream()
                .mapToInt(button -> button.getHashWithFace(this));
        return IntOpenHashSet.toSet(stream);
    }

}
