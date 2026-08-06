package dev.matswuuu.scp.queue.hud.config;

import dev.matswuuu.scp.util.TranslatableObject;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QueueHudProperties {

    @NotNull
    private Type type;
    @NotBlank
    private String title;
    @NotNull
    private TranslatableObject description;
    @NotBlank
    private String image;

    // For icon type
    private Color color = Palette.BLACK_62;
    // For banner type
    private String mode = "";

    public enum Type {
        ICON,
        BANNER
    }

}
