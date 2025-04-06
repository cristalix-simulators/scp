package dev.matswuuu.scp.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Gun extends VItem {

    public static final String TYPE = "GUN";
    public static final String BULLETS_CAPACITY = "bullets-capacity";
    public static final String DAMAGE = "damage";
    public static final String RECHARGE_DURATION = "recharge-duration";
    public static final String SHOOT_COOLDOWN = "shoot-cooldown";
    public static final String BULLETS = "bullets";

    String id;

    @NonFinal
    int bullets;

    public Gun(String name, String id) {
        super(name);
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

}
