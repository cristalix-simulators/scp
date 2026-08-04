package dev.matswuuu.sprukkit.guide;

import dev.matswuuu.guide.zone.ZoneProvider;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.build.models.IZone;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprukkitZoneProvider implements ZoneProvider {

    GameWorldService gameWorldService;

    @Override
    public IZone getZone(String targetZone) {
        return gameWorldService.getUniqueZone(targetZone);
    }

}
