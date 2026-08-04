package dev.matswuuu.sprukkit.wada.health;

import gg.cristalix.wada.component.healthdisplay.data.HealthDisplayFlag;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Function;

@ConfigurationProperties("sprukkit.wada.health")
@Configuration
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HealthConfiguration {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.#");

    List<HealthDisplayFlag> flags = List.of();
    double verticalPosition;

    @Bean
    public Function<Double, String> damageFormatFunction() {
        return (damage) -> {
            damage = Math.floor(damage * 10) / 10;
            if (damage == 0) return "";
            return "&c-%s &r\uE19A".formatted(DECIMAL_FORMAT.format(damage));
        };
    }

}
