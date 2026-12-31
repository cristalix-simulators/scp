package dev.matswuuu.scp.lifecycle;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.player.SCPSessionPlayer;

public interface PlayerGameLifecycle extends GameLifecycle {

    default void onPlayerJoin(SCPSessionPlayer player, GameSCPArena arena) {

    }

    default void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {

    }

}
