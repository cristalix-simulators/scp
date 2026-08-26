package dev.matswuuu.scp.player;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.match.MatchResult;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.util.*;

@Data
public class SCPSessionPlayer implements SCPPlayer {

    private UUID id;
    private CosmeticsData cosmetics = new CosmeticsData();
    private Map<String, Long> cooldownMap = new HashMap<>();
    private Map<StatisticsKey, Long> statisticsMap = new EnumMap<>(StatisticsKey.class);
    private StateMap stateMap = new StateMap();
    private Role role;
    private List<String> availableRoles = Collections.emptyList();
    /**
     * Все роли игрока, которые назначались ему за игру
     */
    private List<String> allRoles = new ArrayList<>();
    private Map<String, Object> metadata = new HashMap<>();

    private int stamina;
    private int revivalCount;
    private List<String> tags = Collections.emptyList();

    /**
     * Результат, с которым игрок завершил игру
     */
    private MatchResult result;

    /**
     * Активен ли Npc-персонаж, заменяющий игрока, пока он в реджойне
     */
    private volatile boolean npcActive;

    /**
     * Мёртв ли игрок и ожидает возрождения волной
     */
    private volatile boolean dead;

    // Cache
    private GameSCPArena arena;
    private MapStructure<?> currentStructure;

    public SCPSessionPlayer(UUID id) {
        this.id = id;
        statisticsMap.put(StatisticsKey.KILLS, 0L);
        statisticsMap.put(StatisticsKey.DEATHS, 0L);
        statisticsMap.put(StatisticsKey.DEALT_DAMAGE, 0L);
        statisticsMap.put(StatisticsKey.RECEIVED_DAMAGE, 0L);
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(id);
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

        var player = getPlayer();
        if (player != null) {
            NBTUtils.setInt(player, SCPNBT.STAMINA, stamina);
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
        if (dead) return false;
        var player = getPlayer();
        if (player != null) return GameUtil.isAlive(player);
        return npcActive;
    }

    public void setWalkSpeed(float speed) {
        speed = Math.clamp(speed, 0, 1);
        getPlayer().setWalkSpeed(speed);
    }

}
