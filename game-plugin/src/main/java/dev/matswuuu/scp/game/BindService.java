package dev.matswuuu.scp.game;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.item.MapItemMenu;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindService {

    public static final String CATEGORY = "SCP";

    MapItemMenu mapItemMenu;
    Wada wada;

    public void sendBinds(SCPSessionPlayer scpPlayer) {
        var itemMenuKey = KeyBinding.builder()
                .defaultKey(35) // H
                .category(CATEGORY)
                .description(SCPi18n.SCP_GAME_BIND_ITEM_MENU)
                .onPlayerPressed((_, _) -> mapItemMenu.open(scpPlayer))
                .build();
        wada.getKeyBindingManager().add(scpPlayer.getPlayer(), itemMenuKey);
    }

}
