package dev.matswuuu.sprukkit.message.validator;

import org.bukkit.entity.Player;

public interface PayloadValidator {

    boolean isValid(Player player, String channel, Object message);

}
