package dev.matswuuu.simulator;

import lombok.Getter;

public enum RollSpeed {
    DEFAULT("Обычное"),
    FAST("Быстрое"),
    AUTO("Авто");

    @Getter
    private final String displayName;

    RollSpeed(String displayName) {
        this.displayName = displayName;
    }
}
