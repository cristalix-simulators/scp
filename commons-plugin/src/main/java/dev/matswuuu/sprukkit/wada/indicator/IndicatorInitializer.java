package dev.matswuuu.sprukkit.wada.indicator;

import gg.cristalix.wada.Wada;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class IndicatorInitializer {

    IndicatorConfiguration indicatorConfiguration;
    Wada wada;

    @PostConstruct
    public void init() {
        var indicatorManager = wada.getIndicatorVisibilityManager();
        indicatorManager.disable(indicatorConfiguration.getDisabled());
    }

}
