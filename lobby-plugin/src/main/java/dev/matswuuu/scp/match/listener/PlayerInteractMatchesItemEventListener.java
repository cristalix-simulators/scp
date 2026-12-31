package dev.matswuuu.scp.match.listener;

import dev.matswuuu.scp.match.ActiveMatchMenu;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractMatchesItemEventListener implements Listener {

    private static final String KEY = "matches";

    ActiveMatchMenu matchMenu;

    @EventHandler
    public void onEvent(PlayerInteractEvent event) {
//        if (event.getHand() != EquipmentSlot.HAND) return;
//
//        var action = event.getAction();
//        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
//
//        var value = NBTUtils.getString(event.getItem(), "scp", "");
//        if (value.equals(KEY)) {
//            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(event.getPlayer());
//            matchMenu.open(gamePlayer);
//        }
    }

}
