package dev.matswuuu.scp.lobby.player.data;

import dev.matswuuu.guide.player.GuidePlayer;
import dev.matswuuu.guide.GuideState;
import dev.matswuuu.scp.lobby.map.build.data.BuildProfile;
import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.StateMap;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.sprukkit.multiarena.player.SessionGamePlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document("${MONGO_COLLECTION}")
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPGamePlayer extends SessionGamePlayer implements SCPPlayer, GuidePlayer {

    List<Long> matches = new ArrayList<>();
    /**
     * Key - название роли
     */
    Map<String, RoleData> roleDataMap = new HashMap<>();
    Set<String> roles = new HashSet<>();
    Map<StatisticsKey, Long> topData = new EnumMap<>(StatisticsKey.class);
    CosmeticsData cosmetics = new CosmeticsData();
    BuildProfile buildProfile = new BuildProfile();
    GuideState guideState = new GuideState();

    int coins;
    int xp;

    /**
     * Принудительно поставленная роль, которая будет у
     * игрока в игре
     */
    @Transient
    String chosenRole;
    /**
     * Принудительно поставленная ссылка на карту, которая
     * будет в игре. Если в игре несколько игроков с установленной
     * картой, то выберется случайный
     */
    @Transient
    String chosenMap;

    // Session
    @Transient
    StateMap stateMap = new StateMap();

    public SCPGamePlayer(UUID id) {
        super(id);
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

    @Override
    public Map<String, Long> getCooldownMap() {
        return Map.of();
    }

    @Override
    public GuideState getGuideState() {
        return guideState;
    }

    @Override
    public void setGuideState(GuideState guideState) {
        this.guideState = guideState;
    }

}
