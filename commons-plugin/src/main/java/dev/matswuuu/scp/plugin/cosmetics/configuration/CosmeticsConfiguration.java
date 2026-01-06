package dev.matswuuu.scp.plugin.cosmetics.configuration;

import dev.matswuuu.scp.cosmetics.*;
import dev.matswuuu.scp.cosmetics.configuration.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Set;

@ConfigurationProperties("scp.cosmetics")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CosmeticsConfiguration {

    Map<String, Currency> currencyMap;
    List<CosmeticsCategory> categories;
    Map<String, LootBoxProperties> lootBoxes;

    /*
    The only reason why we use this is: spring doesn't
    support polymorphic deserialization as jackson does
    */
    Map<String, AuraProperties> auras;
    Map<String, TagProperties> tags;
    Map<String, SoundProperties> sounds;
    Map<String, ParticleProperties> particles;

    public Map<String, ? extends CosmeticsProperties> getPropertiesMap(CosmeticsType type) {
        return switch (type) {
            case ITEM_SKIN -> null;
            case ROLE_SKIN -> null;
            case TAG -> tags;
            case PARTICLE -> particles;
            case AURA -> auras;
            case SOUND -> sounds;
        };
    }

}
