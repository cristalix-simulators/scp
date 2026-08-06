package dev.matswuuu.scp.config.rebirth;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Map;
import java.util.SequencedMap;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RebirthConfig {

    Duration waveTime;
    Duration teleportWaitTime;
    Duration invulnerabilityTime;
    Duration visibilityWaitTime;
    int maxWave;
    double minPercent;
    Map<String, Double> basePercent;
    Map<String, Map<String, Double>> rolePercent;
    Map<String, Map<String, Double>> tiedPercent;
    Map<String, Map<String, Double>> tiedEscapedPercent;
    Map<String, Double> rebornFee;
    int scpDamage;
    double scpDamagePercent;
    Duration officeStayTime;
    double officeReachPercent;
    double streetReachPercent;
    SequencedMap<String, Integer> mtfRebornWave;
    SequencedMap<String, Integer> chaosRebornWave;

}
