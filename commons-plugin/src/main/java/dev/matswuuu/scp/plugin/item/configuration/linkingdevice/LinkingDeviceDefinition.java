package dev.matswuuu.scp.plugin.item.configuration.linkingdevice;

import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkingDeviceDefinition extends ItemDefinition {

    Duration linkDuration;
    int maxDistance;
    double targetSlowness;

}
