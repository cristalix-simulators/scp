package dev.matswuuu.scp.item.config.scp;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;

import java.time.Duration;

@Data
public class SCP268ItemDefinition extends ItemDefinition {

    private Duration actionDuration;
    private Duration cooldown;

}
