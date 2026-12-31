package dev.matswuuu.scp.cosmetics;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.cosmetics.configuration.ParticleProperties;
import dev.matswuuu.scp.cosmetics.configuration.SoundProperties;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AuraProperties.class, name = "aura"),
        @JsonSubTypes.Type(value = ParticleProperties.class, name = "particle"),
        @JsonSubTypes.Type(value = SoundProperties.class, name = "sound"),
        @JsonSubTypes.Type(value = TagProperties.class, name = "tag")
})
public class CosmeticsPropertiesMixin {

}
