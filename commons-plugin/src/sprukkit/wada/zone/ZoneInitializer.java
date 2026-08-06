package dev.matswuuu.sprukkit.wada.zone;

import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.wada.WadaConfiguration;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.zone.data.Zone;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ZoneInitializer {

    GameWorldService gameWorldService;
    Wada wada;
    WadaConfiguration wadaConfiguration;

    public void init(ZoneProperties zoneProperties) {
        var location = gameWorldService.getUniquePointLocation(zoneProperties.getLocation());
        var key = zoneProperties.getKey();
        var visibleWhenEmpty = zoneProperties.isVisibleWhenEmpty();
        var size = zoneProperties.getSize();
        var color = zoneProperties.getColor();
        var particle = zoneProperties.isParticle();
        var height = zoneProperties.getHeight();

        var zone = Zone.builder()
                .location(location)
                .key(key)
                .visibleWhenEmpty(visibleWhenEmpty)
                .metadata(zoneProperties.getMetadata())
                .size(size)
                .color(color)
                .particle(particle)
                .height(height)
                .build();
        wada.getZoneManager().add(zone);
    }

    @PostConstruct
    public void init() {
        for (var zoneProperties : wadaConfiguration.getZones()) {
            init(zoneProperties);
        }
    }

}
