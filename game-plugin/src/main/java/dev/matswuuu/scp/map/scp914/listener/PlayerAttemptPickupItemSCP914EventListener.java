package dev.matswuuu.scp.map.scp914.listener;

import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerAttemptPickupItemSCP914EventListener
        implements BukkitEventListener<PlayerAttemptPickupItemEvent> {

    SCP914Manager scp914Manager;

    @Override
    public void onEvent(PlayerAttemptPickupItemEvent event) {
        var item = event.getItem();
        var ownerId = NBTUtils.getUUID(item, SCPNBT.SCP_914_PLAYER);
        if (ownerId == null) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var owner = Bukkit.getPlayer(ownerId);
        if (GameUtil.isAlive(owner) && !ownerId.equals(playerId)) {
            event.setCancelled(true);
            return;
        }

        NBTUtils.removeKey(item, SCPNBT.SCP_914_PLAYER);
        for (var structure : scp914Manager.getStructures()) {
            structure.getInputItemMap().remove(playerId, item.getItemStack());
        }
    }

}
