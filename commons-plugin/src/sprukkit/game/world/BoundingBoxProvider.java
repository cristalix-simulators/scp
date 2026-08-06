package dev.matswuuu.sprukkit.game.world;

import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;

import java.util.Map;

@FunctionalInterface
public interface BoundingBoxProvider {

    Map<String, BoundingBox> getBoundingBoxes();

}
