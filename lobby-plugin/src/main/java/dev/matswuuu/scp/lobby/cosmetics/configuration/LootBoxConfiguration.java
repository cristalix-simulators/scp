package dev.matswuuu.scp.lobby.cosmetics.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties("scp.loot-case")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootBoxConfiguration {

    Set<LootBoxProperties> cases;

}
