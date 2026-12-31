package dev.matswuuu.scp.cosmetics.configuration;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParticleProperties extends CosmeticsProperties {

    Set<String> particles;

    @Override
    public CosmeticsType getType() {
        return CosmeticsType.PARTICLE;
    }

}
