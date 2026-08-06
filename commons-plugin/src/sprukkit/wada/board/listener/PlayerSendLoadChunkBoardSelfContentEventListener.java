package dev.matswuuu.sprukkit.wada.board.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.board.BoardService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.diamondden.api.PlayerSendLoadChunkEvent;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSendLoadChunkBoardSelfContentEventListener
        implements BukkitEventListener<PlayerSendLoadChunkEvent> {

    BoardService boardService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(PlayerSendLoadChunkEvent event) {
        var player = event.getPlayer();
        boardService.updateSelfContent(player, false);
    }

}
