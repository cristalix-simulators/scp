package dev.matswuuu.sprukkit.game.cooldown;

import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import ru.cristalix.core.i18n.I18n;
import lombok.experimental.UtilityClass;
import org.bukkit.command.CommandSender;

import java.util.concurrent.TimeUnit;

@UtilityClass
public class CommandCooldowns {

    public boolean check(CooldownService cooldownService, CommandSender sender, String id,
                         long value, TimeUnit timeUnit, String message, Runnable runnable) {
        var name = sender.getName();
        if (cooldownService.hasCooldown(name, id)) {
            if (message != null && !message.isBlank()) {
                I18n.sendTranslatableMessage(sender, message);
            }
            return false;
        }

        runnable.run();
        cooldownService.setCachedCooldown(name, id, value, timeUnit);
        return true;
    }

    public boolean check(CooldownService cooldownService, CommandSender sender, String id,
                         long value, TimeUnit timeUnit, Runnable runnable) {
        return check(cooldownService, sender, id, value, timeUnit, "sprukkit.command.cooldown", runnable);
    }

}
