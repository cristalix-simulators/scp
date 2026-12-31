package dev.matswuuu.scp.item.config.scp;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;

import java.time.Duration;

@Data
public class SCP428VItemDefinition extends ItemDefinition {

    private Duration travelTime;
    private Duration cooldown;

}
