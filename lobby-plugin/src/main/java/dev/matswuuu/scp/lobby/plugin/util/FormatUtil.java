package dev.matswuuu.scp.lobby.plugin.util;

import lombok.experimental.UtilityClass;

import java.text.DecimalFormat;

@UtilityClass
public class FormatUtil {

    public final DecimalFormat FORMAT = new DecimalFormat("###.##");

    public String format(double number) {
        return FORMAT.format(number);
    }

}
