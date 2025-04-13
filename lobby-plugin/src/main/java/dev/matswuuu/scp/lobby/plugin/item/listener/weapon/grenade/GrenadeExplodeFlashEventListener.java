package dev.matswuuu.scp.lobby.plugin.item.listener.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.PlayerState;
import dev.matswuuu.scp.lobby.plugin.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.phrases.Phrase;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeExplodeFlashEventListener
        implements BukkitEventListener<GrenadeExplodeEvent> {

    Wada wada;

    @Override
    public void onEvent(GrenadeExplodeEvent event) {
        var grenade = event.getThrownGrenade();
        var itemStack = grenade.getItemStack();
        if (!NBTUtils.hasKey(itemStack, ItemNBT.FLASH_GRENADE_FLASH_DURATION)) return;

        var duration = NBTUtils.getLong(itemStack, ItemNBT.FLASH_GRENADE_FLASH_DURATION);
        var removeTime = System.currentTimeMillis() + duration * 1_000;
        var screenDimmer = wada.getChunkUpdateScreenDimmer();

        for (var entity : event.getVictims()) {
            if (!(entity instanceof Player player)) continue;

            var gamePlayer = Costyl.players.get(player.getUniqueId());
            gamePlayer.getStateMap().put(PlayerState.FLASHED, removeTime);
            screenDimmer.sendScreenDimmer(player, Color.WHITE, 0, 0, duration);
        }
    }

}
