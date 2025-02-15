package dev.matswuuu.scp.lobby.plugin.listener.queue;

import dev.matswuuu.scp.lobby.plugin.service.match.MatchService;
import dev.matswuuu.scp.lobby.plugin.service.role.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerJoinQueueEventListener implements {

    RoleService roleService;

    @Override
    public void onEvent(GamePlayerJoinQueueEvent event) {

    }

}
