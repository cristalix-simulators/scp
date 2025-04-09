package dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.gun;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShotgunDefinition extends AbstractGunDefinition {

    int maxDamage;

}
