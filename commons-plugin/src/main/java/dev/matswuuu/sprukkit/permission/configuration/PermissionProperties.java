package dev.matswuuu.sprukkit.permission.configuration;

import dev.matswuuu.sprukkit.data.permission.SprukkitGroup;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ConfigurationProperties("sprukkit.core.permission")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionProperties {

    Collection<SprukkitGroup> groups = List.of();
    Map<UUID, String> groupMembers = Map.of();

}
