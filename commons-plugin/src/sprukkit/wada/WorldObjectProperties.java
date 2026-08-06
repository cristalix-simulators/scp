package dev.matswuuu.sprukkit.wada;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PROTECTED)
@Data
public abstract class WorldObjectProperties {

    @NotBlank
    String location;
    String key = "";
    boolean visibleWhenEmpty = true;
    Map<String, Object> metadata = Map.of();

}
