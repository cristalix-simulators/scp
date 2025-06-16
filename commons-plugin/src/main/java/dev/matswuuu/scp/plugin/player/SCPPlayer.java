package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.util.*;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPPlayer implements Cooldownable {

    final UUID id;

    Map<String, Long> cooldownMap = new HashMap<>();
    StateMap stateMap = new StateMap();
    Role role;

    int stamina;

    @Override
    public String getUniqueId() {
        return id.toString();
    }

    @Override
    public Map<String, Long> getCooldownMap() {
        return cooldownMap;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(id);
    }

    public double getHealth() {
        var player = getPlayer();
        return player.getHealth();
    }

    public void setHealth(double health) {
        var player = getPlayer();
        var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        player.setHealth(Math.min(health, attribute.getBaseValue()));
    }

}
