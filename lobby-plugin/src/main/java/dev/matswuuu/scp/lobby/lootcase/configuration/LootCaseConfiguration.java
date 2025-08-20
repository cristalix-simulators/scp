package dev.matswuuu.scp.lobby.lootcase.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Set;

@ConfigurationProperties("scp.loot-case")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootCaseConfiguration {

    Set<LootCaseProperties> cases;

}
