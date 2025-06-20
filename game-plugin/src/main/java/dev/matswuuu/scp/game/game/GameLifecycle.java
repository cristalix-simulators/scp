package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;

public interface GameLifecycle {

    void initialize(SCPArena arena);

    void stop(SCPArena arena);

    void onPlayerQuit(SCPSessionPlayer player, SCPArena arena);

}
