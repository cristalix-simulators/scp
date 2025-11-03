package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;

public interface PlayerGameLifecycle extends GameLifecycle {

    void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena);

}
