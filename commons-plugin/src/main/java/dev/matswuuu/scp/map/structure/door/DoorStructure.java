package dev.matswuuu.scp.map.structure.door;

import dev.matswuuu.scp.map.PermissionedObject;
import dev.matswuuu.scp.map.annotation.MetadataValue;
import dev.matswuuu.scp.map.scheme.door.DoorScheme;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DoorStructure extends AbstractDoorStructure<DoorScheme> implements PermissionedObject {

    @MetadataValue
    private int accessLevel;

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
