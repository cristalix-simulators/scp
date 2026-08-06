package dev.matswuuu.scp.game.configuration;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GameConfig {

    @NotBlank
    private String loadingImageUrl;

}
