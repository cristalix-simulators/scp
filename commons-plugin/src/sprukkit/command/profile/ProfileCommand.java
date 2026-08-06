package dev.matswuuu.sprukkit.command.profile;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.IBukkitCommanderService;

@ConditionalOnProperty(
        name = ProfileCommand.PROPERTY,
        havingValue = "true",
        matchIfMissing = true
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileCommand {

    public static final String PROPERTY = "sprukkit.command.profile";
    public static final String PERMISSION = "sprukkit.command.profile";

    ProfileCapeCommand profileCapeCommand;
    ProfileCopyCommand profileCopyCommand;
    ProfileSkinCommand profileSkinCommand;

    @PostConstruct
    public void register() {
        var command = BukkitCommand.builder()
                .name("profile")
                .permission(PERMISSION)
                .subCommand(profileCapeCommand.build())
                .subCommand(profileCopyCommand.build())
                .subCommand(profileSkinCommand.build())
                .build();
        IBukkitCommanderService.get().registerCommand(command);
    }

}
