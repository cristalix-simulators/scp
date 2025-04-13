package dev.matswuuu.scp.item;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ItemNBT {

    public final String NAME = "name";
    public final String TYPE = "type";

    public final String GUN_TYPE = "gun";
    public final String GUN_BULLETS_CAPACITY = "bullets-capacity";
    public final String GUN_DAMAGE = "damage";
    public final String GUN_MAX_DISTANCE = "max-distance";
    public final String GUN_RECHARGE_DURATION = "recharge-duration";
    public final String GUN_SHOOT_COOLDOWN = "shoot-cooldown";
    public final String GUN_BULLET_RADIUS = "bullet-radius";
    public final String GUN_BULLETS = "bullets";
    public final String SHOTGUN_MAX_DAMAGE = "max-damage";

    public final String GRENADE_TYPE = "grenade";
    public final String GRENADE_RADIUS = "radius";
    public final String GRENADE_EXPLOSION_PARTICLE = "explosion-particle";
    public final String GRENADE_PARTICLE_COUNT = "particle-count";
    public final String GRENADE_SPEED_MULTIPLIER = "speed-multiplier";
    public final String GRENADE_EXPLOSION_TIME = "explosion-time";
    public final String FRAG_GRENADE_MAX_DAMAGE = "max-damage";
    public final String FLASH_GRENADE_FLASH_DURATION = "flash-duration";

    public final String CONSUMABLE_TYPE = "consumable";
    public final String CONSUMABLE_USAGE_DURATION = "usage-duration";
    public final String CONSUMABLE_ACTION_DURATION = "action-duration";

    public final String HEALING_TYPE = "healing";
    public final String HEALING_HEALTH_REGENERATION = "health-regeneration";
    public final String HEALING_STAMINA_REGENERATION = "stamina-regeneration";

}
