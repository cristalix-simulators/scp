package dev.matswuuu.sprukkit.wada.indicator;

import gg.cristalix.wada.component.indicator.data.Indicator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@ConfigurationProperties("sprukkit.wada.hud")
@Configuration
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IndicatorConfiguration {

    private static final String ALL = "ALL";

    Indicator[] disabled = new Indicator[0];

    private Indicator[] getElements(Collection<String> elements) {
        Indicator[] indicatorElements;
        if (elements.contains(ALL)) {
            indicatorElements = Indicator.values();
        } else {
            indicatorElements = elements.stream()
                    .map(Indicator::valueOf)
                    .toArray(Indicator[]::new);
        }

        return indicatorElements;
    }

    public void setDisabled(Collection<String> elements) {
        this.disabled = getElements(elements);
    }

}
