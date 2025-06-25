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

import java.util.*;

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
    @Min(1)
    int health;
    @Min(0)
    float walkSpeed = 0.2F;
    int damage;
    boolean canPickupItems = true;

    Set<PlayerState> states = EnumSet.noneOf(PlayerState.class);
    Set<Movement> disableMovements = EnumSet.noneOf(Movement.class);
    List<InventoryItem> inventory = List.of();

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
