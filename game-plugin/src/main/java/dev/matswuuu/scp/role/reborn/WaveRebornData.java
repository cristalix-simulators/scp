package dev.matswuuu.scp.role.reborn;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WaveRebornData {

    final Map<String, Double> probabilityMap = new HashMap<>();

    long nextWaveTime;

    // MTF
    double dealtSCPDamage;

    // Chaos
    Map<UUID, Long> officeStayTime = new HashMap<>();
    boolean reachedOffice;
    boolean reachedStreet;

    public void reset() {
        probabilityMap.clear();
        nextWaveTime = 0;
        dealtSCPDamage = 0;
        officeStayTime.clear();
        reachedOffice = false;
        reachedStreet = false;
    }

    /**
     * Сброс одноразовых событий зон Хаоса (офисы/улица),
     * выполняется после каждой волны возрождения
     */
    public void resetZoneEvents() {
        officeStayTime.clear();
        reachedOffice = false;
        reachedStreet = false;
    }

    public String getRebornGroup() {
        var e = Collections.max(probabilityMap.entrySet(), Map.Entry.comparingByValue());
        return e.getKey();
    }

}
