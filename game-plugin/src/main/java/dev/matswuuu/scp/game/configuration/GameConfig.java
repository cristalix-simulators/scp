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
    /**
     * Время, спустя которое матч принудительно заканчивается ничьёй
     * (+1 победа всем оставшимся в живых)
     */
    private Duration drawTime = Duration.ofMinutes(30);

}
