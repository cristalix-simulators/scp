package dev.matswuuu.scp.lobby.plugin.weapon;

import java.time.Duration;

public interface CacheCooldownable {

    String getId();

    Duration getCooldown();

}
