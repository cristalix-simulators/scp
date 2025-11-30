package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import gg.cristalix.wada.common.world.holder.MetadataHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.data.mongodb.repository.Meta;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SCPPlayer extends Cooldownable, MetadataHolder {

    int MAX_STAMINA = 500;

    @Override
    default String getUniqueId() {
        return getId().toString();
    }

    UUID getId();

    default Player getPlayer() {
        return Bukkit.getPlayer(getId());
    }

    StateMap getStateMap();

    Role getRole();

    double getHealth();

    void setHealth(double health);

    int getStamina();

    void setStamina(int stamina);

    List<String> getTags();

    void setTags(List<String> tags);

    Map<String, Object> getMetadata();

    default void putMetadata(String key, Object value) {
        var metadata = getMetadata();
        metadata.put(key, value);
    }
//
    @SuppressWarnings("unchecked")
    default <T> T removeMetadata(String key) {
        var metadata = getMetadata();
        return (T) metadata.remove(key);
    }
//
//    @SuppressWarnings("unchecked")
//    default <T> T getMetadata(String key) {
//        var metadata = getMetadata();
//        return (T) metadata.get(key);
//    }
//
//    default <T> T getMetadata(String key, T defaultValue) {
//        var value = this.<T>getMetadata(key);
//        return value == null ? defaultValue : value;
//    }

    CosmeticsData getCosmetics();

}
