package dev.matswuuu.scp.game.configuration;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
public class GameProperties {

    @NotBlank
    private String loadingImageUrl;

}
