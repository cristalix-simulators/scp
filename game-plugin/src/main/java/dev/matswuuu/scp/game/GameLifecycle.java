package dev.matswuuu.scp.game;

import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;

public interface GameLifecycle {

    void initialize(SCPArena arena);

    void stop(SCPArena arena);

}
