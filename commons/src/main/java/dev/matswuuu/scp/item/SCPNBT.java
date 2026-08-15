package dev.matswuuu.scp.item;

import dev.matswuuu.scp.GameClass;
import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class SCPNBT {
    
    private final Set<String> TAGS = new HashSet<>();

    public final String INVULNERABLE = registerNbt("invulnerable");
    public final String TEXTURE_KEY = "scp";
    public final String GAME = "game-item";

    public final String NAME = registerNbt("name");
    public final String TYPE = registerNbt("type");
    public final String ANTI_STACK = registerNbt("anti-stack");
    public final String CAN_BE_DROPPED = registerNbt("can-be-dropped");
    public final String MAX_DISTANCE = registerNbt("max-distance");
    public final String COOLDOWN = registerNbt("cooldown");
    public final String ACTION_DURATION = registerNbt("action-duration");
    public final String DROPPED_OWNER = registerNbt("dropped-owner");

    public final String CARD_TYPE = registerNbt("card");
    public final String CARD_ACCESS_LEVEL = registerNbt("access-level");

    public final String TYING_DEVICE_TYPE = registerNbt("tying-device");
    public final String TYING_DURATION = registerNbt("td-duration");
    public final String TIED_SLOWNESS = registerNbt("td-slowness");
    public final String TYABLE_ROLES = registerNbt("td-roles");

    public final String CAMOUFLAGE_ENABLED = registerNbt("camouflage-enabled");
    public final String CAMOUFLAGE_DISABLED = registerNbt("camouflage-disabled");
    public final String CAMOUFLAGE_TYPE = registerNbt("camouflage");
    public final String CAMOUFLAGE_ROLES = registerNbt("camouflage-roles");
    public final String CAMOUFLAGE_STATE = registerNbt("camouflage-state");

    public final String BULLET_TYPE = registerNbt("bullet");

    public final String GUN_TYPE = registerNbt("gun");
    public final String GUN_BULLETS_CAPACITY = registerNbt("bullets-capacity");
    public final String GUN_DAMAGE = registerNbt("damage");
    public final String GUN_RECHARGE_DURATION = registerNbt("recharge-duration");
    public final String GUN_SHOOT_COOLDOWN = registerNbt("shoot-cooldown");
    public final String GUN_BULLET_RADIUS = registerNbt("bullet-radius");
    public final String GUN_BULLETS = registerNbt("bullets");
    public final String GUN_BULLET_TYPE = registerNbt("bullet-type");
    public final String SHOTGUN_MAX_DAMAGE = registerNbt("max-damage");
    public final String MG_FR_0_MTF_DAMAGE = registerNbt(String.format("mg-fr-0-%s-damage", GameClass.MTF));
    public final String MG_FR_0_CHAOS_DAMAGE = registerNbt(String.format("mg-fr-0-%s-damage", GameClass.CHAOS));
    public final String MG_FR_0_SCP_DAMAGE = registerNbt(String.format("mg-fr-0-%s-damage", GameClass.SCP));
    public final String MICRO_HID_TYPE = registerNbt("mh-type");
    public final String MICRO_HID_PREPARING_TIME = registerNbt("mh-preparing-time");
    public final String MICRO_HID_SHOOTING_TIME = registerNbt("mh-shooting-time");
    public final String MICRO_HID_STOPPING_TIME = registerNbt("mh-stopping-time");
    public final String MICRO_HID_DAMAGE_REDUCTION = registerNbt("mh-damage-reduction");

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

    public final String HEALING_TYPE = registerNbt("healing");
    public final String HEALING_HEALTH_REGENERATION = registerNbt("health-regeneration");
    public final String HEALING_STAMINA_REGENERATION = registerNbt("stamina-regeneration");
    public final String HEALING_INSTANT_HEALTH_REGENERATION = registerNbt("instant-health-regeneration");
    public final String HEALING_INSTANT_STAMINA_REGENERATION = registerNbt("instant-stamina-regeneration");
    public final String HEALING_REMOVE_EFFECTS = registerNbt("remove-effects");

    public final String SCP_207 = registerNbt("scp-207");
    public final String SCP_207_SPRINTING_DAMAGE = registerNbt("scp-207-sprinting-damage");
    public final String SCP_207_WALKING_DAMAGE = registerNbt("scp-207-walking-damage");
    public final String SCP_207_SNEAKING_DAMAGE = registerNbt("scp-207-sneaking-damage");

    public final String SCP_268 = registerNbt("scp-268");

    public final String SCP_428_V = registerNbt("scp-428-v");
    public final String SCP_428_V_TIME = registerNbt("scp-428-v-time");

    // Player
    public final String STAMINA = registerNbt("stamina");
    public final String UNLIMITED_STAMINA = registerNbt("unlimited-stamina");

    // Metadata
    public final String CAMOUFLAGE_ROLE = registerNbt("camouflage-role");

    public final String SCP_914_PLAYER = registerNbt("scp-914-player");
    public final String TIED_DATA = registerNbt("tied-player-owner");

    private String registerNbt(String nbt) {
        assert !TAGS.contains(nbt);
        TAGS.add(nbt);
        return nbt;
    }

    public Set<String> getTags() {
        return new HashSet<>(TAGS);
    }

}
