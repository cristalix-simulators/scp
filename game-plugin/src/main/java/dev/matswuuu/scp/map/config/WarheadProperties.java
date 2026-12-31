package dev.matswuuu.scp.map.config;

import lombok.Data;

import java.time.Duration;
import java.util.Set;

@Data
public class WarheadProperties {

    private Duration autoStartTime;
    private Duration detonationDuration;
    private Set<String> killingZones;

}
