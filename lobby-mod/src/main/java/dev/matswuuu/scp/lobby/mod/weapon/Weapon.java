package dev.matswuuu.scp.lobby.mod.weapon;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Weapon {

    String name;
    double cooldown;

    @NonFinal
    int bullets;

}
