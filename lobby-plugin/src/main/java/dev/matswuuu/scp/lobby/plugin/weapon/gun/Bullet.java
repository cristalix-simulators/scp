package dev.matswuuu.scp.lobby.plugin.weapon.gun;

import dev.matswuuu.scp.item.VItem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bullet extends VItem {

    @NonFinal
    int amount;

    public Bullet(String name) {
        super(name);
    }

}
