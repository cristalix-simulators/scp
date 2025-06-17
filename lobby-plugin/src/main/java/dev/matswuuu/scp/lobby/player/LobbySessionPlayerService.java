package dev.matswuuu.scp.lobby.player;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class LobbySessionPlayerService implements SessionPlayerService {

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        return null;
    }

}
