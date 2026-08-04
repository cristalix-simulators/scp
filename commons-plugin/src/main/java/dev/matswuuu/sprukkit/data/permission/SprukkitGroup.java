package dev.matswuuu.sprukkit.data.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.HashMapPropertiesContainer;
import ru.cristalix.core.permissions.IGroup;

import java.util.Map;
import java.util.Set;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SprukkitGroup extends HashMapPropertiesContainer
        implements IGroup, TexturedGroup {

    String name = "";
    String fullName = "";
    String prefix = "";
    String tabPrefix = "";
    String nameColor = "";
    String prefixColor = "";
    String tabPrefixColor = "";
    String chatMessageColor = "";
    int priority = 0;
    boolean staffGroup;
    boolean defaultGroup;
    Set<String> permissions = Set.of();
    String skin;
    String cape;

    @Override
    public boolean isStaffGroup() {
        return staffGroup;
    }

    @Override
    public boolean isDefault() {
        return defaultGroup;
    }

    @Override
    public Map<String, Object> getPayload() {
        return Map.of();
    }

}
