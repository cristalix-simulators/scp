package dev.matswuuu.scp.lobby.match.listener;

import dev.matswuuu.scp.lobby.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.lobby.match.ActiveMatchMenu;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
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
public class PlayerInteractMatchesItemEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    private static final String KEY = "matches";

    ActiveMatchMenu matchMenu;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        var value = NBTUtils.getString(event.getItem(), "scp", "");
        if (value.equals(KEY)) {
            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(event.getPlayer());
            matchMenu.open(gamePlayer);
        }
    }

}
