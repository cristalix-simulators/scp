package dev.matswuuu.scp.player.data;

import dev.matswuuu.scp.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.player.persistence.SCPPlayerDocument;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.player.StateMap;
import dev.matswuuu.scp.player.StatisticsKey;
import dev.matswuuu.scp.role.configuration.Role;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

@Data
public class SCPGamePlayer implements SCPPlayer {

    private UUID id;
    private Map<String, Integer> purchasedDonate = new HashMap<>();
    private List<Long> matches = new ArrayList<>();
    /**
     * Key - название роли
     */
    private Map<String, RoleData> roleDataMap = new HashMap<>();
    private Set<String> roles = new HashSet<>();
    private Map<StatisticsKey, Long> topData = new EnumMap<>(StatisticsKey.class);
    private CosmeticsData cosmetics = new CosmeticsData();
    private long unbanTime;
//    private BuildProfile buildProfile = new BuildProfile();
//    GuideState guideState = new GuideState();

    private int coins;
    private int xp;

    /**
     * Принудительно поставленная роль, которая будет у
     * игрока в игре
     */
    private String chosenRole;
    /**
     * Принудительно поставленная ссылка на карту, которая
     * будет в игре. Если в игре несколько игроков с установленной
     * картой, то выберется случайный
     */
    private String chosenMap;

    // Session
    private StateMap stateMap = new StateMap();

    public Player getPlayer() {
        return Bukkit.getPlayer(id);
    }

    public SCPPlayerDocument toDocument() {
        SCPPlayerDocument document = new SCPPlayerDocument();
        document.write(this);
        return document;
    }

    @Override
    public StateMap getStateMap() {
        return stateMap;
    }

    @Override
    public Role getRole() {
        return Role.NULL;
    }

    @Override
    public double getHealth() {
        return 0;
    }

    @Override
    public void setHealth(double health) {

    }

    @Override
    public int getStamina() {
        return 0;
    }

    @Override
    public void setStamina(int stamina) {

    }

    @Override
    public List<String> getTags() {
        return List.of();
    }

    @Override
    public void setTags(List<String> tags) {

    }

    @Override
    public Map<String, Object> getMetadata() {
        return Map.of();
    }

//
//    @Override
//    public GuideState getGuideState() {
//        return guideState;
//    }
//
//    @Override
//    public void setGuideState(GuideState guideState) {
//        this.guideState = guideState;
//    }

}
