package dev.matswuuu.scp.game.player;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.StateMap;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPSessionPlayer extends ArenaPlayer implements SCPPlayer {

    Map<CosmeticsType, String> cosmetics = new EnumMap<>(CosmeticsType.class);
    Map<String, Long> cooldownMap = new HashMap<>();
    StateMap stateMap = new StateMap();
    Role role;
    List<String> availableRoles;

    int stamina;
    int revivalCount;

    public SCPSessionPlayer(UUID id) {
        super(id);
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

    @Override
    public CosmeticsData getCosmetics() {
        var data = new CosmeticsData();
        data.setSelected(cosmetics);
        return data;
    }

    public boolean isAlive() {
        return getPlayer().getGameMode() != GameMode.SPECTATOR;
    }

}
