package dev.matswuuu.sprukkit.command.profile;

import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@ConditionalOnBean(ProfileCommand.class)
@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileCopyCommand {

    IAccountService accountService;
    IPermissionService permissionService;

    public BukkitCommand build() {
        var target = new PlayerArgument("target");
        var copyTarget = StringArgument.builder()
                .name("copyTarget")
                .tabCompleter(SprukkitTabCompleters::onlinePlayers)
                .build();

        return BukkitCommand.builder()
                .name("copy")
                .permission(ProfileCommand.PERMISSION)
                .argument(target, copyTarget)
                .handler(exec -> {
                    var sender = exec.getSender().getDelegate();
                    var targetPlayer = exec.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
                    var copyTargetValue = exec.getArgumentValue(copyTarget);
                    Validate.notNull(copyTargetValue, "copy target cannot be null");

                    CompletableFuture<UUID> future;
                    try {
                        var copyId = UUID.fromString(copyTargetValue);
                        future = CompletableFuture.completedFuture(copyId);
                    } catch (IllegalArgumentException ignored) {
                        future = accountService.getUuidByName(copyTargetValue);
                    }

                    future.thenCompose(copyId -> {
                        if (copyId == null) {
                            return CompletableFuture.failedFuture(new IllegalArgumentException());
                        } else {
                            return permissionService.getPermissionContext(copyId).thenAccept(context -> {
                                var textures = context.getTextures();
                                var skin = textures.get("skinURL");
                                PlayerUtil.setSkin(targetPlayer, skin);
                                var cape = textures.get("cloakURL");
                                PlayerUtil.setCape(targetPlayer, cape);
                            });
                        }
                    }).exceptionally(e -> {
                        sender.sendMessage("Invalid name");
                        log.debug("Invalid name", e);
                        return null;
                    });
                })
                .build();
    }

}
