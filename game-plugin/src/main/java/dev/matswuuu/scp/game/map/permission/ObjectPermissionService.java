package dev.matswuuu.scp.game.map.permission;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.map.PermissionedObject;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ObjectPermissionService {

    public boolean hasEnoughPermission(Player player, PermissionedObject object) {
        var itemStack = player.getInventory().getItemInMainHand();
        var accessLevel = NBTUtils.getInt(itemStack, SCPNBT.CARD_ACCESS_LEVEL);
        var requiredLevel = object.getAccessLevel();

        if (requiredLevel > accessLevel) {
            HudUtil.sendMessage(SCPi18n.SCP_ITEM_CARD_LOW_LEVEL, player, requiredLevel);
            return false;
        } else {
            return true;
        }
    }

}
