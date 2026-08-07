package dev.matswuuu.scp.permission;

import dev.matswuuu.config.ConfigSupplier;
import ru.cristalix.core.permissions.IPermissionContext;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class PermissionService {

    private final ConfigSupplier<PermissionConfig> permissionConfig;

    public PermissionService(ConfigSupplier<PermissionConfig> permissionConfig) {
        this.permissionConfig = permissionConfig;
    }

    public void loadPermissions(IPermissionContext context) {
        PermissionConfig config = permissionConfig.get();
        Set<String> permissions = new HashSet<>(config.getGlobalPermissions());
        permissions.addAll(config.getPermissions().getOrDefault(context.getId(), Collections.emptySet()));
        context.addPermissions(permissions);
    }

}
