package dev.matswuuu.scp.lobby.map.build;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

@ConfigurationProperties("scp.map.build")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BuildMapProperties {

    Set<String> restrictedSchemes;

}
