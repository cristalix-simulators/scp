package dev.matswuuu.sprukkit.permission.configuration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.HashMapPropertiesContainer;
import ru.cristalix.core.formatting.Color;
import ru.cristalix.core.permissions.IGroup;

import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NullGroup extends HashMapPropertiesContainer implements IGroup {

    public static final String NAME = "*";
    public static final NullGroup INSTANCE = new NullGroup();

    String name = "null";
    String fullName = "null";
    String prefix = "null";
    String tabPrefix = "null";
    String nameColor = Color.BLACK.toString();
    String prefixColor = Color.BLACK.toString();
    String tabPrefixColor = Color.BLACK.toString();
    String chatMessageColor = Color.BLACK.toString();
    boolean staffGroup = false;
    int priority = -1;
    boolean isDefault = false;
    Set<String> permissions = Set.of();

    @Override
    public Map<String, Object> getPayload() {
        return Map.of();
    }

}
