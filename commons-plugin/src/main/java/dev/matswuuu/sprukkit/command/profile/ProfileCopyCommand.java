package dev.matswuuu.sprukkit.command.profile;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@SubCommand(
        parent = ProfileCommand.class,
        value = @Command(
                aliases = "copy",
                permissions = ProfileCommand.PERMISSION
        )
)
@ConditionalOnBean(ProfileCommand.class)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileCopyCommand {

    IAccountService accountService;
    IPermissionService permissionService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) Player target,
                        @Completer(PlayerCompleterHandler.class) String copyTarget) {
        Assert.notNull(copyTarget, "copy target cannot be null");

        CompletableFuture<UUID> future;
        try {
            var copyId = UUID.fromString(copyTarget);
            future = CompletableFuture.completedFuture(copyId);
        } catch (IllegalArgumentException ignored) {
            future = accountService.getUuidByName(copyTarget);
        }

        future.thenCompose(copyId -> {
            if (copyId == null) {
                return CompletableFuture.failedFuture(new IllegalArgumentException());
            } else {
                return permissionService.getPermissionContext(copyId).thenAccept(context -> {
                    var textures = context.getTextures();
                    var skin = textures.get("skinURL");
                    PlayerUtil.setSkin(target, skin);
                    var cape = textures.get("cloakURL");
                    PlayerUtil.setCape(target, cape);
                });
            }
        }).exceptionally(e -> {
            sender.sendMessage("Invalid name");
            log.debug("Invalid name", e);
            return null;
        });
    }

}
