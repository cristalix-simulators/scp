package dev.matswuuu.sprukkit.wada.npc.configuration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties("sprukkit.wada.npc")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlexibleNpcConfiguration {

    Set<FlexibleNpcProperties> properties = Set.of();

}
