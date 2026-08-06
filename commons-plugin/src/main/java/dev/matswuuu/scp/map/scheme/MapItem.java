package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.condition.Condition;
import dev.matswuuu.scp.condition.Conditional;
import dev.matswuuu.scp.map.WorldObject;
import dev.matswuuu.scp.item.config.GameItem;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Collections;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MapItem extends WorldObject implements Conditional {

    GameItem item;
    Set<Condition> conditions = Collections.emptySet();

    public MapItem(Vector pos) {
        super(pos, BlockFace.NORTH);
    }

    @Override
    public Set<Condition> getConditions() {
        return conditions;
    }

}
