package dev.matswuuu.sprukkit.multiarena.arena.configuration;

import dev.matswuuu.multiarena.data.arena.ArenaProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Data
public class MultiArenaConfig {

    @NotEmpty
    private Map<String, Map<String, ArenaProperties>> tags;

    public void setTags(Map<String, Map<String, ArenaProperties>> tags) {
        for (var e : tags.entrySet()) {
            var name = e.getKey();
            for (var e2 : e.getValue().entrySet()) {
                var type = e2.getKey();
                var arenaProperties = e2.getValue();
                arenaProperties.setName(name);
                arenaProperties.setType(type);
            }
        }

        this.tags = tags;
    }

}
