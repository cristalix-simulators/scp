package dev.matswuuu.sprukkit.wada.nametag;

import gg.cristalix.wada.component.nametag.data.SeeThroughWallsFlag;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collection;
import java.util.Collections;

@ConfigurationProperties("sprukkit.wada.nametag")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NameTagProperties {

    boolean seeThroughWalls;
    boolean multiline;
    boolean renderNameIfInvisible;
    boolean vanillaStyle;
    Collection<SeeThroughWallsFlag> flags = Collections.emptyList();

}
