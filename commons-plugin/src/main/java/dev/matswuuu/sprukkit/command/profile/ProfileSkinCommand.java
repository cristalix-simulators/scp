package dev.matswuuu.sprukkit.command.profile;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = ProfileCommand.class,
        value = @Command(
                aliases = "skin",
                permissions = ProfileCommand.PERMISSION
        )
)
@ConditionalOnBean(ProfileCommand.class)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileSkinCommand {

    GamePlayerService gamePlayerService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) Player target,
                        @DefaultValue String skin) {
        if (skin == null || skin.isBlank()) {
            gamePlayerService.setOriginalSkin(target);
            log.info("'{}' reset '{}' skin to default", sender.getName(), target.getName());
        } else {
            PlayerUtil.setSkin(target, skin);
            log.info("'{}' set '{}' skin '{}'", sender.getName(), target.getName(), skin);
        }
    }

}
