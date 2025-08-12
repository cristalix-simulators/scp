package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;

public interface PlayerGameLifecycle extends GameLifecycle {

    void onPlayerQuit(SCPSessionPlayer player, SCPArena arena);

}
