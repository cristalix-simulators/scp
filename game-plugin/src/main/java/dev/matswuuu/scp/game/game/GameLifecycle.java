package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;

public interface GameLifecycle {

    default void preinitialize(SCPArena arena) {

    }

    default void initialize(SCPArena arena) {

    }

    default void stop(SCPArena arena) {

    }

}
