package dev.matswuuu.scp.queue.banner.config;

import dev.matswuuu.scp.util.TranslatableObject;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Value;

@Data
public class QueueBannerProperties {

    @NotBlank
    private String location;
    @NotBlank
    private String arenaType;
    @NotBlank
    private String arenaName;
    @NotNull
    private TranslatableObject text;

}
