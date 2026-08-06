package dev.matswuuu.sprukkit.wada.board.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.board.BoardService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitBoardSelfContentEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    BoardService boardService;

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        boardService.removeSelfContent(player);
    }

}
