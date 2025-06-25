package dev.matswuuu.scp.plugin.item.configuration.weapon.gun;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MGFR0Definition extends AbstractGunDefinition {

    Map<String, Integer> roleDamage;

}
