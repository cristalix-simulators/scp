package dev.matswuuu.scp.plugin.role.configuration;

import dev.matswuuu.scp.plugin.chat.ChatType;
import dev.matswuuu.scp.plugin.item.configuration.GameItem;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Role {

    public static final Role NULL = new Role();

    static {
        NULL.setName("null");
        NULL.setGroup("null");
        NULL.setSubgroup("null");
        NULL.setHealth(1);
    }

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
    boolean spawnCorpse = true;

    Model model;

    Set<PlayerState> states = EnumSet.noneOf(PlayerState.class);
    Set<Movement> disableMovements = EnumSet.noneOf(Movement.class);
    List<ChatType> chats = Collections.emptyList();
    List<GameItem> inventory = Collections.emptyList();

    public String getLocalizedName() {
        return I18nPattern.ROLE_NAME.formatted(name);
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
