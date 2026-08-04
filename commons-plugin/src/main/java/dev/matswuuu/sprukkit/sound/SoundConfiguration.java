package dev.matswuuu.sprukkit.sound;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties("sprukkit.sound")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SoundConfiguration {

    public static final String DISABLE_ALL = "*";

    Set<String> disable = Set.of();

}
