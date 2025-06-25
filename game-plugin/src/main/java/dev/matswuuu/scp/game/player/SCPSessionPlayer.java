package dev.matswuuu.scp.game.player;

import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.StateMap;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPSessionPlayer extends ArenaPlayer implements SCPPlayer {

    Map<String, Long> cooldownMap = new HashMap<>();
    StateMap stateMap = new StateMap();
    Role role;

    int stamina;
    int revivalCount;

    public SCPSessionPlayer(UUID id) {
        super(id);
    }

    @Override
    public String getUniqueId() {
        return id.toString();
    }

    @Override
    public Map<String, Long> getCooldownMap() {
        return cooldownMap;
    }

    @Override
    public StateMap getStateMap() {
        return stateMap;
    }

    @Override
    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public double getHealth() {
        var player = getPlayer();
        return player.getHealth();
    }

    @Override
    public void setHealth(double health) {
        var player = getPlayer();
        var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        player.setHealth(Math.min(health, attribute.getBaseValue()));
    }

    @Override
    public int getStamina() {
        return stamina;
    }

    @Override
    public void setStamina(int stamina) {
        stamina = Math.min(stamina, SCPPlayer.MAX_STAMINA);

        if (this.stamina != stamina) {
            var player = getPlayer();
            NBTUtils.setInt(player, "stamina", stamina);
        }

        this.stamina = stamina;
    }

    public boolean isAlive() {
        return getPlayer().getGameMode() != GameMode.SPECTATOR;
    }

}
