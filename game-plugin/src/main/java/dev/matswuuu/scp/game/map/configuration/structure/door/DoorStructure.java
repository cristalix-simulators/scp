package dev.matswuuu.scp.game.map.configuration.structure.door;

import com.google.common.collect.Lists;
import dev.matswuuu.scp.game.map.annotation.MetadataValue;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.scp.game.map.permission.PermissionedObject;
import dev.matswuuu.scp.game.map.configuration.scheme.door.DoorScheme;
import dev.matswuuu.scp.game.map.door.DoorState;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.O;
import dev.matswuuu.sprukkit.util.WorldUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.List;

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
