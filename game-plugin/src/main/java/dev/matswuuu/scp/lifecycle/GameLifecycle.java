package dev.matswuuu.scp.lifecycle;

import dev.matswuuu.scp.arena.GameSCPArena;
import org.bukkit.event.Listener;

public interface GameLifecycle extends Listener {

    default void preinitialize(GameSCPArena arena) {

    }

    default void initialize(GameSCPArena arena) {

    }

    default void stop(GameSCPArena arena) {

    }

}
