package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface SCPPlayer extends Cooldownable {

    int MAX_STAMINA = 500;

    UUID getId();

    Player getPlayer();

    StateMap getStateMap();

    Role getRole();

    double getHealth();

    void setHealth(double health);

    int getStamina();

    void setStamina(int stamina);

}
