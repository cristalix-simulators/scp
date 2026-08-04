package dev.matswuuu.sprukkit.multiarena.data.arena;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.multiarena.data.queue.QueueProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.multiarena.ArenaInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@NoArgsConstructor
public class ArenaProperties {

    String name;
    String type;
    @Min(1)
    int minPlayers;
    @Min(1)
    int maxPlayers;
    int initPlayers = -1;
    @NotNull
    Map<String, Object> settings = Map.of();

    public void setMinPlayers(int minPlayers) {
        this.minPlayers = minPlayers;
        this.initPlayers = Math.max(initPlayers, minPlayers);
    }

    public ArenaInfo getArenaInfo() {
        var stringJson = GlobalSerializers.toJson(settings);
        var jsonObject = GlobalSerializers.fromJson(stringJson, JsonObject.class);
        return ArenaInfo.builder()
                .name(name)
                .type(type)
                .minPlayers(initPlayers)
                .maxPlayers(maxPlayers)
                .settings(jsonObject)
                .build();
    }

}