package dev.matswuuu.sprukkit.core.initializer;

import com.mojang.authlib.properties.PropertyMap;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.adapter.InstantConverter;

import java.time.Instant;

@Component
public class GlobalSerializerSInitializer {

    @PostConstruct
    public void init() {
        GlobalSerializers.configure((builder) -> {
            builder.registerTypeAdapter(PropertyMap.class, new PropertyMap.Serializer());
            builder.registerTypeAdapter(Instant.class, new InstantConverter());
        });
    }

}
