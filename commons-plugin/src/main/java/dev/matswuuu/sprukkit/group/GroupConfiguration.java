package dev.matswuuu.sprukkit.group;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@ConfigurationProperties("sprukkit.group")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupConfiguration {

    Map<String, String> readableNames;

    @Bean
    public Map<String, String> groupsReadableNames() {
        return readableNames;
    }

}
