package dev.matswuuu.scp.cosmetics.configuration;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SoundProperties extends CosmeticsProperties {

    String soundLocation;

    @Override
    public CosmeticsType getType() {
        return CosmeticsType.SOUND;
    }

}
