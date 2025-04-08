package dev.matswuuu.scp.lobby.plugin.item.listener.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.item.service.ItemService;
import dev.matswuuu.scp.lobby.plugin.item.service.weapon.grenade.GrenadeService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractionGrenadeEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    ItemService itemService;
    GrenadeService grenadeService;

    @Override
    public boolean isIgnoringCancelled() {
        return true;
    }

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        if (itemService.getCurrentItemType(player).equals(ItemNBT.GRENADE_TYPE)) {
            var gamePlayer = Costyl.players.get(player.getUniqueId());
            grenadeService.throwGrenade(gamePlayer);
        }
    }

}
