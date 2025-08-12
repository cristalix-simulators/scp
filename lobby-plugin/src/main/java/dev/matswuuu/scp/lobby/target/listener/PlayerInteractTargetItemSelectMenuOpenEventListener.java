package dev.matswuuu.scp.lobby.target.listener;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.plugin.item.menu.ItemSelectMenu;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractTargetItemSelectMenuOpenEventListener
        implements BukkitEventListener<PlayerInteractAtEntityEvent> {

    ItemSelectMenu itemSelectMenu;

    @Override
    public void onEvent(PlayerInteractAtEntityEvent event) {
        var entity = event.getRightClicked();
        if (!NBTUtils.getBoolean(entity, "target")) return;

        var player = event.getPlayer();
        itemSelectMenu.open(player, Set.of(ItemGroup.GRENADE, ItemGroup.GUN));
    }

}
