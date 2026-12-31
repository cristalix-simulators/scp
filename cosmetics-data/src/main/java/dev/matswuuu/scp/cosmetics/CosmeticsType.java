package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.scp.cosmetics.configuration.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum CosmeticsType {
    ITEM_SKIN(TagProperties.class),
    ROLE_SKIN(TagProperties.class),
    TAG(TagProperties.class),
    PARTICLE(ParticleProperties.class),
    AURA(AuraProperties.class),
    SOUND(SoundProperties.class);

    Class<? extends CosmeticsProperties> propertiesClass;
}
