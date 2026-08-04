package dev.matswuuu.sprukkit.wada.health;

import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.healthdisplay.data.HealthDisplay;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HealthInitializer {

    HealthConfiguration healthConfiguration;
    Wada wada;
    @Qualifier("damageFormatFunction")
    Function<Double, String> damageFormatFunction;

    @PostConstruct
    public void init() {
        var healthDisplayManager = wada.getHealthDisplayManager();
        var flags = healthConfiguration.getFlags();
        if (!flags.isEmpty()) {
            var healthDisplay = HealthDisplay.builder()
                    .flags(flags)
                    .verticalPosition(healthConfiguration.getVerticalPosition())
                    .build();
            healthDisplayManager.enable(healthDisplay);
            healthDisplayManager.enableEntityDamageDisplay(damageFormatFunction);
        }
    }

}
