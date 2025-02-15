package dev.matswuuu.scp.lobby.plugin.configuration.role;

import ru.cristalix.core.display.messages.MovementInput;

import java.util.Map;
import java.util.Set;

public record Role(String name,
                   String group,
                   double probability, // -1 : 1
                   int health,
                   Set<Movement> disableMovements,
                   Map<Integer, InventoryItemProperties> inventory) {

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
