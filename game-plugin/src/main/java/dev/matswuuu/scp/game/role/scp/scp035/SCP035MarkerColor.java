package dev.matswuuu.scp.game.role.scp.scp035;

import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum SCP035MarkerColor {
    RED(Palette.RED_LIGHT),
    BLUE(Palette.BLUE_LIGHT),;

    Color color;
}
