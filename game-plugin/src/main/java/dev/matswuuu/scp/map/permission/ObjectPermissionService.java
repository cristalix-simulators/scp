package dev.matswuuu.scp.map.permission;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.map.PermissionedObject;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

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
