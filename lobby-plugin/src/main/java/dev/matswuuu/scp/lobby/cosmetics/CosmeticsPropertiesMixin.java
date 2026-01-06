package dev.matswuuu.scp.lobby.cosmetics;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.cosmetics.configuration.*;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AuraProperties.class, name = "aura"),
        @JsonSubTypes.Type(value = ParticleProperties.class, name = "particle"),
        @JsonSubTypes.Type(value = SoundProperties.class, name = "sound"),
        @JsonSubTypes.Type(value = TagProperties.class, name = "tag")
})
@JsonMixin(CosmeticsProperties.class)
public class CosmeticsPropertiesMixin {

}
