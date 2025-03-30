package dev.matswuuu.scp.lobby.plugin.item.listener.weapon.gun;

import dev.matswuuu.scp.item.Gun;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.item.service.weapon.gun.GunService;
import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractionGunEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    GunService gunService;

    @Override
    public boolean isIgnoringCancelled() {
        return true;
    }

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        if (gunService.hasGun(player)) {
            gunService.shoot(Costyl.players.get(player.getUniqueId()));
        }
    }

}
