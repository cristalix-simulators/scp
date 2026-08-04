package dev.matswuuu.sprukkit.wada;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.wada.board.configuration.BoardProperties;
import dev.matswuuu.sprukkit.wada.zone.ZoneProperties;
import dev.matswuuu.wada.WadaAddons;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties("sprukkit.wada")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WadaConfiguration {

    Set<BoardProperties> boards = Set.of();
    Set<ZoneProperties> zones = Set.of();

    @Bean
    public Wada wada(AbstractSpringPlugin plugin,
                     Set<WadaCustomizer> customizers) {
        var wada = Wada.initialize(plugin);
        for (var customizer : customizers) {
            customizer.customize(wada);
        }
        return wada;
    }

    @ConditionalOnProperty(
            value = "sprukkit.wada-addons.enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    @Bean
    public WadaAddons wadaAddons(Wada wada) {
        return WadaAddons.initialize(wada, true);
    }

}
