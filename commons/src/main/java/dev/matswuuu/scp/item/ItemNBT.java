package dev.matswuuu.scp.item;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class ItemNBT {
    
    private final Set<String> TAGS = new HashSet<>();

    public final String NAME = registerNbt("name");
    public final String TYPE = registerNbt("type");
    public final String CAN_BE_DROPPED = registerNbt("can-be-dropped");
    public final String MAX_DISTANCE = registerNbt("max-distance");
    public final String COOLDOWN = registerNbt("cooldown");

    public final String CARD_TYPE = registerNbt("card");
    public final String CARD_ACCESS_LEVEL = registerNbt("access-level");

    public final String LINKING_DEVICE_TYPE = registerNbt("linking-device");
    public final String LINKING_DURATION = registerNbt("ld-duration");
    public final String LINKING_TARGET_SLOWNESS = registerNbt("ld-target-slowness");

    public final String BULLET_TYPE = registerNbt("bullet");

    public final String GUN_TYPE = registerNbt("gun");
    public final String GUN_BULLETS_CAPACITY = registerNbt("bullets-capacity");
    public final String GUN_DAMAGE = registerNbt("damage");
    public final String GUN_RECHARGE_DURATION = registerNbt("recharge-duration");
    public final String GUN_SHOOT_COOLDOWN = registerNbt("shoot-cooldown");
    public final String GUN_BULLET_RADIUS = registerNbt("bullet-radius");
    public final String GUN_BULLETS = registerNbt("bullets");
    public final String SHOTGUN_MAX_DAMAGE = registerNbt("max-damage");

    public final String GRENADE_TYPE = registerNbt("grenade");
    public final String GRENADE_RADIUS = registerNbt("radius");
    public final String GRENADE_EXPLOSION_PARTICLE = registerNbt("explosion-particle");
    public final String GRENADE_PARTICLE_COUNT = registerNbt("particle-count");
    public final String GRENADE_SPEED_MULTIPLIER = registerNbt("speed-multiplier");
    public final String GRENADE_EXPLOSION_TIME = registerNbt("explosion-time");
    public final String FRAG_GRENADE_MAX_DAMAGE = registerNbt("max-damage");
    public final String FLASH_GRENADE_FLASH_DURATION = registerNbt("flash-duration");

    public final String CONSUMABLE_TYPE = registerNbt("consumable");
    public final String CONSUMABLE_USAGE_DURATION = registerNbt("usage-duration");
    public final String CONSUMABLE_ACTION_DURATION = registerNbt("action-duration");

    public final String HEALING_TYPE = registerNbt("healing");
    public final String HEALING_HEALTH_REGENERATION = registerNbt("health-regeneration");
    public final String HEALING_STAMINA_REGENERATION = registerNbt("stamina-regeneration");

    public final String SCP_428_V = registerNbt("scp-428-v");
    public final String SCP_428_V_TIME = registerNbt("scp-428-v-time");

    private String registerNbt(String nbt) {
        assert !TAGS.contains(nbt);
        TAGS.add(nbt);
        return nbt;
    }

    public Set<String> getTags() {
        return new HashSet<>(TAGS);
    }

}
