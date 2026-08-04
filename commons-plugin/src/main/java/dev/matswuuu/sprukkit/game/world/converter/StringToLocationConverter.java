package dev.matswuuu.sprukkit.game.world.converter;

import dev.matswuuu.sprukkit.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StringToLocationConverter implements Converter<String, Location> {

    @Lazy
    @Autowired
    GameWorldService gameWorldService;

    @Override
    public Location convert(@NotNull String source) {
        return gameWorldService.getUniquePointLocation(source.split("\\."));
    }

}
