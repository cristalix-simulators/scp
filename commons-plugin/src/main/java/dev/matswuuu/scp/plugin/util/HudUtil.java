package dev.matswuuu.scp.plugin.util;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import gg.cristalix.wada.component.alert.builder.ToastMessageBuilder;
import gg.cristalix.wada.component.alert.data.ToastMessage;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import gg.cristalix.wada.Wada;

@UtilityClass
public class HudUtil {

    public void useItem(Player player, ItemStack itemStack,
                        String text, long usageDuration) {
        var itemNbt = NBTUtils.getString(itemStack, "scp");
        useItem(player, itemNbt, text, usageDuration);
    }

    public void useItem(Player player, String nbt,
                        String text, long usageDuration) {
        ModTransferManager.get().send(SCPChannel.ITEM_USE, player, nbt, text, usageDuration);
    }

    public void remove(Player player, ItemStack itemStack) {
        var itemNbt = NBTUtils.getString(itemStack, "scp");
        remove(player, itemNbt);
    }

    public void remove(Player player, String nbt) {
        ModTransferManager.get().send(SCPChannel.ITEM_REMOVE, player, nbt);
    }

    public void sendMessage(String message, Player player, Object... args) {
        var toastMessage = ToastMessage.builder()
                .message(I18n.of(message, args))
                .build();
        Wada.get().getAlertManager().sendToastMessage(toastMessage, player);
    }

    public void sendCooldownLeft(Player player, long cooldown) {
        var timeLeft = TimeFormatter.ofMilliseconds(cooldown)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .get();
        sendMessage(I18n.of(SCPi18n.SCP_UTIL_COOLDOWN, timeLeft), player);
    }

}
