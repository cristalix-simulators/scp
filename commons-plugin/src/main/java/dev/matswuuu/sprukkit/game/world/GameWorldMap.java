package dev.matswuuu.sprukkit.game.world;

import dev.matswuuu.sprukkit.game.world.data.GameWorld;

import java.util.LinkedHashMap;

public class GameWorldMap extends LinkedHashMap<Object, GameWorld> {

    public void add(GameWorld gameWorld) {
        var gameWorldName = gameWorld.getName();
        var world = gameWorld.getWorld();
        var worldName = world.getName();

        put(gameWorldName, gameWorld);
        put(gameWorldName.hashCode(), gameWorld);
        put(worldName, gameWorld);
        put(worldName.hashCode(), gameWorld);
    }

    public void remove(GameWorld gameWorld) {
        entrySet().removeIf(entry -> entry.getValue().equals(gameWorld));
    }

}
