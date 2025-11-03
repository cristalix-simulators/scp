package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.game.arena.GameSCPArena;

public interface GameLifecycle {

    default void preinitialize(GameSCPArena arena) {

    }

    default void initialize(GameSCPArena arena) {

    }

    default void stop(GameSCPArena arena) {

    }

}
