package dev.matswuuu.sprukkit.wada.nametag;

import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.nametag.data.NameTag;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@EnableConfigurationProperties(NameTagProperties.class)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NameTagInitializer {

    NameTagProperties nametagProperties;
    Wada wada;

    @PostConstruct
    public void init() {
        var nameTagManager = wada.getNameTagManager();
        var nametag = NameTag.builder()
                .seeThroughWalls(nametagProperties.isSeeThroughWalls())
                .multiLine(nametagProperties.isMultiline())
                .renderNameIfInvisible(nametagProperties.isRenderNameIfInvisible())
                .vanillaStyle(nametagProperties.isVanillaStyle())
                .flags(nametagProperties.getFlags())
                .build();
        nameTagManager.enable(nametag);
    }

}
