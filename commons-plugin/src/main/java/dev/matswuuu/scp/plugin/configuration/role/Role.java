package dev.matswuuu.scp.plugin.configuration.role;

import dev.matswuuu.scp.plugin.item.configuration.InventoryItem;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import ru.cristalix.core.display.messages.MovementInput;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Role {

    String name; // e.g. SCP-096-2, complex-guard
    String group; // e.g. SCP, MTF
    String subgroup; // e.g. SCP-096, MTF
    double probability;
    int health;
    float walkSpeed = 0.1F;
    int damage;

    Set<Movement> disableMovements = Set.of();
    List<InventoryItem> inventory = List.of();

    public MovementInput movementInput() {
        return MovementInput.builder()
                .allowForward(!disableMovements.contains(Movement.FORWARD))
                .allowBackwards(!disableMovements.contains(Movement.BACKWARDS))
                .allowLeft(!disableMovements.contains(Movement.LEFT))
                .allowRight(!disableMovements.contains(Movement.RIGHT))
                .allowJumps(!disableMovements.contains(Movement.JUMP))
                .allowShift(!disableMovements.contains(Movement.SHIFT))
                .allowSprint(!disableMovements.contains(Movement.SPRINT))
                .build();
    }

    public enum Movement {
        FORWARD,
        BACKWARDS,
        LEFT,
        RIGHT,
        JUMP,
        SHIFT,
        SPRINT
    }

}
