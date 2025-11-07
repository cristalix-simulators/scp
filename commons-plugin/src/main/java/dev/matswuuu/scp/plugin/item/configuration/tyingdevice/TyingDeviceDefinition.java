package dev.matswuuu.scp.plugin.item.configuration.tyingdevice;

import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TyingDeviceDefinition extends ItemDefinition {

    Duration linkDuration;
    int maxDistance;
    float slowness;
    List<String> tieableRoles;

}
