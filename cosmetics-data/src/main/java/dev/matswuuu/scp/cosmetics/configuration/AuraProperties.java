package dev.matswuuu.scp.cosmetics.configuration;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuraProperties extends CosmeticsProperties {

    String imagePath;

    @Override
    public CosmeticsType getType() {
        return CosmeticsType.AURA;
    }

}
