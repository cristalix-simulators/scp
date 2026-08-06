package dev.matswuuu.scp.item.config.tyingdevice;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;

import java.time.Duration;

@Data
public class TyingDeviceDefinition extends ItemDefinition {

    private Duration linkDuration;
    private int maxDistance;
    private float slowness;

}
