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
public class ProfileCapeCommand {

    GamePlayerService gamePlayerService;

    public BukkitCommand build() {
        var target = new PlayerArgument("target");
        var cape = StringArgument.builder().name("cape").required(false).build();

        return BukkitCommand.builder()
                .name("cape")
                .permission(ProfileCommand.PERMISSION)
                .argument(target, cape)
                .handler(exec -> {
                    var sender = exec.getSender().getDelegate();
                    var targetPlayer = exec.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
                    var capeValue = exec.getArgumentValue(cape);

                    if (capeValue == null || capeValue.isBlank()) {
                        gamePlayerService.setOriginalCape(targetPlayer);
                        log.info("'{}' reset '{}' cape to default", sender.getName(), targetPlayer.getName());
                    } else {
                        PlayerUtil.setCape(targetPlayer, capeValue);
                        log.info("'{}' set '{}' cape '{}'", sender.getName(), targetPlayer.getName(), capeValue);
                    }
                })
                .build();
    }

}
