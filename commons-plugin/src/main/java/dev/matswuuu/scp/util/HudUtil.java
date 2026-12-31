package dev.matswuuu.scp.util;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.util.SCPChannel;
import ru.cristalix.core.i18n.I18n;
import dev.matswuuu.scp.util.NBTUtils;
import gg.cristalix.wada.component.alert.builder.ToastMessageBuilder;
import gg.cristalix.wada.component.alert.data.ToastMessage;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import gg.cristalix.wada.Wada;

import java.util.concurrent.TimeUnit;

@UtilityClass
public class HudUtil {

    public void useItem(Player player, ItemStack itemStack,
                        String text, long usageDuration) {
        var itemNbt = NBTUtils.getString(itemStack, "scp");
        useItem(player, itemNbt, text, usageDuration);
    }

    public void useItem(Player player, String nbt,
                        String text, long usageDuration) {
        new ModTransfer()
                .writeString(nbt)
                .writeString(text)
                .writeLong(usageDuration)
                .send(SCPChannel.ITEM_USE, player);
    }

    public void remove(Player player, ItemStack itemStack) {
        var itemNbt = NBTUtils.getString(itemStack, "scp");
        remove(player, itemNbt);
    }

    public void remove(Player player, String nbt) {
        new ModTransfer()
                .writeString(nbt)
                .send(SCPChannel.ITEM_REMOVE, player);
    }

    public void sendMessage(String message, Player player, Object... args) {
        CooldownUtils.execute(player, message, () -> {
            var toastMessage = ToastMessage.builder()
                    .message(I18n.of(message, args))
                    .build();
            Wada.get().getAlertManager().sendToastMessage(toastMessage, player);
        }, 1, TimeUnit.SECONDS);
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
