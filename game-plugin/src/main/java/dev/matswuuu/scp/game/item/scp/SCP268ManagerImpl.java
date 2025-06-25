package dev.matswuuu.scp.game.item.scp;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP268ManagerImpl implements SCP268Manager {

    CooldownService cooldownService;
    SchedulerService schedulerService;
    Wada wada;

    @Override
    public void activate(SCPPlayer scpPlayer, ItemStack itemStack) {
        var id = "scp-268";
        if (cooldownService.hasCooldown(scpPlayer, id)) {
            var cooldown = cooldownService.getCooldown(scpPlayer, id) - System.currentTimeMillis();
            var timeLeft = TimeFormatter.ofMilliseconds(cooldown)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            wada.getAlertManager().sendToastMessage(scpPlayer.getPlayer(),
                    I18n.of(SCPi18n.SCP_UTIL_COOLDOWN, timeLeft));
        } else {
            var player = scpPlayer.getPlayer();

            var duration = (int) NBTUtils.getLong(itemStack, ItemNBT.ACTION_DURATION) / 50;
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 1, false, false));

            NBTUtils.setBoolean(player, ItemNBT.SCP_268, true);
            schedulerService.runTaskLater(() -> NBTUtils.setBoolean(player, ItemNBT.SCP_268, false), duration);

            var cooldown = NBTUtils.getLong(itemStack, ItemNBT.COOLDOWN);
            cooldownService.setCachedCooldown(scpPlayer, id, cooldown, TimeUnit.MILLISECONDS);
            player.setCooldown(itemStack.getType(), (int) (cooldown / 50));
        }
    }

}
