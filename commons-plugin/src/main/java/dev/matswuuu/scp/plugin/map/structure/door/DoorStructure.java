package dev.matswuuu.scp.plugin.map.structure.door;

import dev.matswuuu.scp.plugin.map.PermissionedObject;
import dev.matswuuu.scp.plugin.map.annotation.MetadataValue;
import dev.matswuuu.scp.plugin.map.scheme.door.DoorScheme;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DoorStructure extends AbstractDoorStructure<DoorScheme> implements PermissionedObject {

    @MetadataValue
    int accessLevel;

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
