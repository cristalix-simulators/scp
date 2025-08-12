package dev.matswuuu.scp.game.item.consumable.healing.listener;

import dev.matswuuu.scp.game.item.consumable.healing.FirstAidManager;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcCorpseReviveEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    FirstAidManager firstAidManager;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.getBoolean("corpse")) return;

        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (!ItemUtil.getItemName(itemStack).equals("first-aid")) return;

        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        firstAidManager.revive(scpPlayer, npc);
    }

}
