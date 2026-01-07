package dev.matswuuu.scp.plugin.map.scheme;

import dev.matswuuu.scp.plugin.condition.Condition;
import dev.matswuuu.scp.plugin.condition.Conditional;
import dev.matswuuu.scp.plugin.condition.RoleCondition;
import dev.matswuuu.scp.plugin.map.WorldObject;
import dev.matswuuu.scp.plugin.item.configuration.GameItem;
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
