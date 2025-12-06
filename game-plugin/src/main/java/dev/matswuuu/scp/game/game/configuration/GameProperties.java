package dev.matswuuu.scp.game.game.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("scp.game")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GameProperties {

    String loadingImageUrl;

}
