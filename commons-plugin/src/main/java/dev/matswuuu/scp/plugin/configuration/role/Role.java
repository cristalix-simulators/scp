package dev.matswuuu.scp.plugin.configuration.role;

import ru.cristalix.core.display.messages.MovementInput;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record Role(String name, // e.g. SCP-096-2, complex-guard
                   String group, // e.g. SCP, MTF
                   String subgroup,// e.g. SCP-096, MTF
                   double probability,
                   int health,
                   Set<Movement> disableMovements,
                   List<InventoryItemProperties> inventory) {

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
