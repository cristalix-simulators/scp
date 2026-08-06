package dev.matswuuu.sprukkit.util;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;

import java.text.DecimalFormat;
import java.util.NavigableMap;
import java.util.TreeMap;

@UtilityClass
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NumberFormatter {

    private final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
    private final NavigableMap<Double, String> SUFFIXES = new TreeMap<>();

    static {
        String[] names = {
                "", "K", "M", "B", "T",
                "Qa", "Qi", "Sx", "Sp", "Oc", "No", "Dc",
                "Ud", "Dd", "Td", "Qad", "Qid",
                "Sxd", "Spd", "Ocd", "Nod", "Vg",
                "Uvg", "Dvg", "Tvg", "Qavg", "Qivg",
                "Sxvg", "Spvg", "Ocvg", "Novg"
        };
        for (int i = 1; i < names.length; i++) {
            SUFFIXES.put(Math.pow(10, 3 * i), names[i]);
        }
    }

    public String formatNumber(double value) {
        if (value < 0) return DECIMAL_FORMAT.format(value);
        if (value < 1000) return DECIMAL_FORMAT.format(value);

        var entry = SUFFIXES.floorEntry(value);
        var divideBy = entry.getKey();
        var suffix = entry.getValue();

        var shortened = value / divideBy;

        return DECIMAL_FORMAT.format(shortened) + suffix;
    }

}