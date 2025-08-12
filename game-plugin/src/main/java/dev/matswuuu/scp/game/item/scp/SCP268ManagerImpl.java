package dev.matswuuu.scp.game.item.scp;

import dev.matswuuu.scp.game.item.ItemCooldownService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP268ManagerImpl implements SCP268Manager {

    ItemCooldownService itemCooldownService;
    SchedulerService schedulerService;

    @Override
    public void activate(SCPPlayer scpPlayer, ItemStack itemStack) {
        if (itemCooldownService.handle(scpPlayer, itemStack)) {
            var player = scpPlayer.getPlayer();
            var duration = (int) NBTUtils.getLong(itemStack, SCPNBT.ACTION_DURATION) / 50;
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 1, false, false));

            NBTUtils.setBoolean(player, SCPNBT.SCP_268, true);
            schedulerService.runTaskLater(() -> NBTUtils.setBoolean(player, SCPNBT.SCP_268, false), duration);
        }
    }

}
