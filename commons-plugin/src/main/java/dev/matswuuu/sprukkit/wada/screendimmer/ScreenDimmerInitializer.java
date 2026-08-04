package dev.matswuuu.sprukkit.wada.screendimmer;

import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.screendimmer.data.ScreenDimmer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ScreenDimmerInitializer {

    ScreenDimmerConfiguration screenDimmerConfiguration;
    Wada wada;

    @PostConstruct
    public void init() {
        var screenDimmerManager = wada.getScreenDimmerManager();

        if (screenDimmerConfiguration.isEnabled()) {
            var screenDimmer = ScreenDimmer.builder().build();
            screenDimmerManager.enable(screenDimmer);
        }
    }

}
