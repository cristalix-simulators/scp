package dev.matswuuu.scp.game.item;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemCooldownService {

    CooldownService cooldownService;

    private String getId(ItemStack itemStack) {
        return NBTUtils.getString(itemStack, SCPNBT.NAME);
    }

    public boolean hasCooldown(SCPPlayer scpPlayer, ItemStack itemStack) {
        var id = getId(itemStack);
        return cooldownService.hasCooldown(scpPlayer, id);
    }

    public void notifyCooldown(SCPPlayer scpPlayer, ItemStack itemStack) {
        var id = getId(itemStack);
        var cooldown = cooldownService.getCooldown(scpPlayer, id) - System.currentTimeMillis();
        HudUtil.sendCooldownLeft(scpPlayer.getPlayer(), cooldown);
    }

    public void setCooldown(SCPPlayer scpPlayer, ItemStack itemStack) {
        var player = scpPlayer.getPlayer();
        var id = getId(itemStack);
        var cooldown = NBTUtils.getLong(itemStack, SCPNBT.COOLDOWN);
        cooldownService.setCachedCooldown(scpPlayer, id, cooldown, TimeUnit.MILLISECONDS);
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
