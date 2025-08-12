package dev.matswuuu.scp.game.map.scp914.configuration;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@ConfigurationProperties("scp.map.scp914")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCP914Configuration {

    Map<String, Map<SCP914Mode, List<SCP914Product>>> recipes;

}
