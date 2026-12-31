package dev.matswuuu.scp.item;

import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.util.CooldownUtils;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemCooldownService {

    private String getId(ItemStack itemStack) {
        return NBTUtils.getString(itemStack, SCPNBT.NAME);
    }

    public boolean hasCooldown(SCPPlayer scpPlayer, ItemStack itemStack) {
        var id = getId(itemStack);
        return CooldownUtils.hasCooldown(scpPlayer.getPlayer().getName(), id);
    }

    public void notifyCooldown(SCPPlayer scpPlayer, ItemStack itemStack) {
        var id = getId(itemStack);
        var cooldown = CooldownUtils.getCooldown(scpPlayer.getPlayer().getName(), id) - System.currentTimeMillis();
        HudUtil.sendCooldownLeft(scpPlayer.getPlayer(), cooldown);
    }

    public void setCooldown(SCPPlayer scpPlayer, ItemStack itemStack) {
        var player = scpPlayer.getPlayer();
        var id = getId(itemStack);
        var cooldown = NBTUtils.getLong(itemStack, SCPNBT.COOLDOWN);
        CooldownUtils.setCooldown(scpPlayer.getPlayer().getName(), id, cooldown, TimeUnit.MILLISECONDS);
        player.setCooldown(itemStack.getType(), (int) (cooldown / 50));
    }

    public boolean handle(SCPPlayer scpPlayer, ItemStack itemStack) {
        if (hasCooldown(scpPlayer, itemStack)) {
            notifyCooldown(scpPlayer, itemStack);
            return false;
        } else {
            setCooldown(scpPlayer, itemStack);
            return true;
        }
    }

}
