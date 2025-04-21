package dev.matswuuu.scp.lobby.plugin.target.configuration;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@ConfigurationProperties("scp.lobby.target")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TargetEntityConfiguration {

    Collection<TargetEntityProperties> entities;

    @Bean
    public Collection<TargetEntityProperties> targets() {
        return entities;
    }

}
