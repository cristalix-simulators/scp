package dev.matswuuu.sprukkit.core;

import org.bukkit.entity.Player;

import java.util.function.Function;

public interface DiscountProvider extends Function<Player, Double> {

}
