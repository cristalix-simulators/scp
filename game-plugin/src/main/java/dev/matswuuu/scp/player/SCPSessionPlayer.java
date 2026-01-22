package dev.matswuuu.scp.player;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.scp.plugin.match.MatchResult;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.StateMap;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.attribute.Attribute;

import java.util.*;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPSessionPlayer extends ArenaPlayer implements SCPPlayer {

    CosmeticsData cosmetics = new CosmeticsData();
    Map<String, Long> cooldownMap = new HashMap<>();
    Map<StatisticsKey, Long> statisticsMap = new EnumMap<>(StatisticsKey.class);
    StateMap stateMap = new StateMap();
    Role role;
    List<String> availableRoles = Collections.emptyList();
    /**
     * Все роли игрока, которые назначались ему за игру
     */
    List<String> allRoles = new ArrayList<>();
    Map<String, Object> metadata = new HashMap<>();

    int stamina;
    int revivalCount;
    List<String> tags = Collections.emptyList();

    /**
     * Результат, с которым игрок завершил игру
     */
    MatchResult result;

    // Cache
    GameSCPArena arena;
    MapStructure<?> currentStructure;

    public SCPSessionPlayer(UUID id) {
        super(id);

        statisticsMap.put(StatisticsKey.KILLS, 0L);
        statisticsMap.put(StatisticsKey.DEATHS, 0L);
        statisticsMap.put(StatisticsKey.DEALT_DAMAGE, 0L);
        statisticsMap.put(StatisticsKey.RECEIVED_DAMAGE, 0L);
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
        this.allRoles.add(role.getSubgroup());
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
    public List<String> getTags() {
        return tags;
    }

    @Override
    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    @Override
    public CosmeticsData getCosmetics() {
        return cosmetics;
    }

    public void addStatistics(StatisticsKey key, long value) {
        statisticsMap.merge(key, value, Long::sum);
    }

    public boolean isAlive() {
        var player = getPlayer();
        return GameUtil.isAlive(player);
    }

    public void setWalkSpeed(float speed) {
        speed = Math.max(0, Math.min(1, speed));
        getPlayer().setWalkSpeed(speed);
    }

}
