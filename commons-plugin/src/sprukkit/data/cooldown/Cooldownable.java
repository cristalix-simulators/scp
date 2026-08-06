package dev.matswuuu.sprukkit.data.cooldown;

import java.util.Map;

public interface Cooldownable {

    String getUniqueId();

    Map<String, Long> getCooldownMap();

}
