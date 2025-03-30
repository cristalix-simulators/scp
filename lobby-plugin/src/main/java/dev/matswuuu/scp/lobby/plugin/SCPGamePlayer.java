package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.scp.item.VItem;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import dev.matswuuu.sprukkit.multiarena.entity.player.SessionGamePlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SCPGamePlayer implements Cooldownable {

    final UUID id;

    Map<String, VItem> items = new HashMap<>();
    Map<String, Long> cooldownMap = new HashMap<>();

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

}
