package dev.matswuuu.scp.permission;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import ru.cristalix.core.event.permission.PermissionContextLoadedEvent;
import ru.cristalix.core.permissions.IPermissionContext;

public class PermissionListener implements Listener {

    private final PermissionService permissionService;

    public PermissionListener(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @EventHandler
    public void onPermissionContextLoaded(PermissionContextLoadedEvent event) {
        IPermissionContext context = event.getContext();
        permissionService.loadPermissions(context);
    }

}
