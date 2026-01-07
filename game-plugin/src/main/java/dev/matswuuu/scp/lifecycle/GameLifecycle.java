package dev.matswuuu.scp.lifecycle;

import dev.matswuuu.scp.arena.GameSCPArena;

public interface GameLifecycle {

    default void preinitialize(GameSCPArena arena) {

    }

    default void initialize(GameSCPArena arena) {

    }

    default void stop(GameSCPArena arena) {

    }

}
