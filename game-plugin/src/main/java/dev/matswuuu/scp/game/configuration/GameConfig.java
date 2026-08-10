package dev.matswuuu.scp.game.configuration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.Duration;
import java.util.Map;

@Data
public class GameConfig {

    @NotBlank
    private String loadingImageUrl;
    @NotEmpty
    private Map<String, Duration> sterilizationNotifications;

}
