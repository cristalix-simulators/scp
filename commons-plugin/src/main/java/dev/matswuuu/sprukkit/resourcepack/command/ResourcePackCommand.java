package dev.matswuuu.sprukkit.resourcepack.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.resourcepack.configuration.ResourcePackProperties;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.SprukkitTranslate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"resource-pack", "rp"},
        description = SprukkitTranslate.COMMAND_DEFAULT_RESOURCE_PACK_DESCRIPTION
)
@ConditionalOnProperty(
        value = "sprukkit.resource-pack.enable-command",
        havingValue = "true",
        matchIfMissing = true
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ResourcePackCommand {

    ResourcePackProperties properties;

    @Cooldown(value = 1, id = "resource-pack-command")
    @CommandHandler
    public void execute(@Sender Player sender) {
        var url = properties.getUrl();
        var hash = properties.getHash();

        if (url == null || hash == null) {
            I18n.sendTranslatableMessage(sender, SprukkitTranslate.COMMAND_DEFAULT_RESOURCE_PACK_FAILED);
        } else {
            sender.setResourcePack(url, hash);
        }
    }

}
