package dev.matswuuu.scp.plugin.configuration.role;

import dev.matswuuu.scp.plugin.item.configuration.InventoryItem;
import dev.matswuuu.scp.plugin.player.PlayerState;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.springframework.validation.annotation.Validated;
import ru.cristalix.core.display.messages.MovementInput;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Role {

    @NotBlank
    String name; // e.g. SCP-096-2, complex-guard
    @NotBlank
    String group; // e.g. SCP, MTF
    @NotBlank
    String subgroup; // e.g. SCP-096, MTF
    double probability;
    @Min(1)
    int health;
    @Min(0)
    float walkSpeed = 0.2F;
    int damage;
    boolean canPickupItems = true;

    Set<PlayerState> states = Set.of();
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
