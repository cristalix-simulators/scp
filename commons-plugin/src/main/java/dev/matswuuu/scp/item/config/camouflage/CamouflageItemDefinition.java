package dev.matswuuu.scp.item.config.camouflage;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;

import java.time.Duration;
import java.util.List;

@Data
public class CamouflageItemDefinition extends ItemDefinition {

    private Duration actionDuration;
    private Duration cooldown;
    private List<String> roles;

}
