package dev.matswuuu.sprukkit.command.profile;

import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;

@ConditionalOnBean(ProfileCommand.class)
@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileSkinCommand {

    GamePlayerService gamePlayerService;

    public BukkitCommand build() {
        var target = new PlayerArgument("target");
        var skin = StringArgument.builder().name("skin").required(false).build();

        return BukkitCommand.builder()
                .name("skin")
                .permission(ProfileCommand.PERMISSION)
                .argument(target, skin)
                .handler(exec -> {
                    var sender = exec.getSender().getDelegate();
                    var targetPlayer = exec.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
                    var skinValue = exec.getArgumentValue(skin);

                    if (skinValue == null || skinValue.isBlank()) {
                        gamePlayerService.setOriginalSkin(targetPlayer);
                        log.info("'{}' reset '{}' skin to default", sender.getName(), targetPlayer.getName());
                    } else {
                        PlayerUtil.setSkin(targetPlayer, skinValue);
                        log.info("'{}' set '{}' skin '{}'", sender.getName(), targetPlayer.getName(), skinValue);
                    }
                })
                .build();
    }

}
