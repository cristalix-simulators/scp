package dev.matswuuu.scp.cosmetics.config;

import dev.matswuuu.scp.cosmetics.*;
import dev.matswuuu.scp.cosmetics.configuration.*;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class CosmeticsConfig {

    private Map<String, Currency> currencyMap;
    private List<CosmeticsCategory> categories;
    private Map<String, LootBoxProperties> lootBoxes;

    /*
    The only reason why we use this is: spring doesn't
    support polymorphic deserialization as jackson does
    */
    private Map<String, AuraProperties> auras;
    private Map<String, TagProperties> tags;
    private Map<String, SoundProperties> sounds;
    private Map<String, ParticleProperties> particles;

    public Map<String, ? extends CosmeticsProperties> getPropertiesMap(CosmeticsType type) {
        return switch (type) {
            case ITEM_SKIN, ROLE_SKIN -> null;
            case TAG -> tags;
            case PARTICLE -> particles;
            case AURA -> auras;
            case SOUND -> sounds;
        };
    }

}
