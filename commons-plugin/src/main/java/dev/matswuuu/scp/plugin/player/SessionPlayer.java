package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SessionPlayer implements Cooldownable {

    final UUID id;

    Map<String, Long> cooldownMap = new HashMap<>();
    StateMap stateMap = new StateMap();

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
