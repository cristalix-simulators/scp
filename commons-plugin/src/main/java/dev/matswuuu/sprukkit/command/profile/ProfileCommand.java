package dev.matswuuu.sprukkit.command.profile;

import dev.matswuuu.sprukkit.command.annotations.Command;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(
        name = ProfileCommand.PROPERTY,
        havingValue = "true",
        matchIfMissing = true
)
@Command(
        aliases = "profile",
        executable = false,
        permissions = ProfileCommand.PERMISSION
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileCommand {

    public static final String PROPERTY = "sprukkit.command.profile";
    public static final String PERMISSION = "sprukkit.command.profile";

}
