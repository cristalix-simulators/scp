package dev.matswuuu.scp.plugin.player.listener;

import com.destroystokyo.paper.profile.ProfileProperty;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinPriorityEventListener
        implements BukkitEventListener<AsyncPlayerPreLoginEvent> {

    IPermissionService permissionService;

    @SneakyThrows
    @Override
    public void onEvent(AsyncPlayerPreLoginEvent event) {
        var profile = event.getPlayerProfile();
        var context = permissionService.getPermissionContext(profile.getId()).get();
        var priority = context.getBestGroup().getPriority();
        profile.setProperty(new ProfileProperty("group.priority", String.valueOf(priority)));
    }

}
