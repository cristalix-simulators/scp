package dev.matswuuu.scp.item.scp;

import dev.matswuuu.scp.item.ItemCooldownService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP268ManagerImpl implements SCP268Manager {

    ItemCooldownService itemCooldownService;
    Plugin plugin;

    @Override
    public void activate(SCPPlayer scpPlayer, ItemStack itemStack) {
        if (itemCooldownService.handle(scpPlayer, itemStack)) {
            var player = scpPlayer.getPlayer();
            var duration = (int) NBTUtils.getLong(itemStack, SCPNBT.ACTION_DURATION) / 50;
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 1, false, false));

            NBTUtils.setBoolean(player, SCPNBT.SCP_268, true);
            Bukkit.getScheduler().runTaskLater(plugin,
                    () -> NBTUtils.setBoolean(player, SCPNBT.SCP_268, false), duration);
        }
    }

}
