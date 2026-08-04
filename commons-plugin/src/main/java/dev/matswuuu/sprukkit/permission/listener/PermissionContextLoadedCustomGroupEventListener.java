package dev.matswuuu.sprukkit.permission.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.permission.configuration.PermissionProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;
import ru.cristalix.core.event.permission.PermissionContextLoadedEvent;
import ru.cristalix.core.permissions.CustomProfile;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.tab.ITabService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PermissionContextLoadedCustomGroupEventListener
        implements BukkitEventListener<PermissionContextLoadedEvent> {

    PermissionProperties permissionProperties;
    IPermissionService permissionService;
    ITabService tabService;

    @Override
    public void onEvent(PermissionContextLoadedEvent event) {
        var context = event.getContext();
        var playerId = context.getId();
        var groupName = permissionProperties.getGroupMembers().get(playerId);
        if (groupName == null) return;

        var group = permissionService.getGroup(groupName);
        context.registerGroup(group);

        var bestGroup = context.getBestGroup();
        context.setCustomProfile(new CustomProfile(bestGroup));

        var player = Bukkit.getPlayer(playerId);
        if (player != null) {
            tabService.update(player);
        }
    }

}
