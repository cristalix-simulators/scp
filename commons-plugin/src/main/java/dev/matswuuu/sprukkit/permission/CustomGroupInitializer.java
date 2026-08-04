package dev.matswuuu.sprukkit.permission;

import dev.matswuuu.sprukkit.permission.configuration.PermissionProperties;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CustomGroupInitializer {

    IPermissionService permissionService;
    PermissionProperties permissionProperties;

    @PostConstruct
    public void init() {
        for (var group : permissionProperties.getGroups()) {
            permissionService.registerGroup(group);
        }
    }

}
