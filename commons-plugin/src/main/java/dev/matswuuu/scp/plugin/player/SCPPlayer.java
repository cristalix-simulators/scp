package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface SCPPlayer extends Cooldownable {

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

    CosmeticsData getCosmetics();

}
