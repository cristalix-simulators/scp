package dev.matswuuu.sprukkit.wada.zone;

import dev.matswuuu.sprukkit.wada.WorldObjectProperties;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

@Validated
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ZoneProperties extends WorldObjectProperties {

    @Min(0)
    double size = 1;
    String color = "BLUE";
    boolean particle = true;
    @Min(0)
    int height = 1;

    public Color getColor() {
        var paletteColor = Palette.valueOf(color);
        return paletteColor == null ? new Color(color) : paletteColor.getColor();
    }

}
