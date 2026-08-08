package dev.matswuuu.scp.leaderboard;

import dev.matswuuu.scp.util.NumberUtils;
import dev.matswuuu.scp.util.TimeFormatter;

import java.util.function.Function;

public enum LeaderboardFormat {
    RAW_NUMBER(number -> String.format("%.0f", number.doubleValue())),
    SHORT_NUMBER(number -> NumberUtils.prettyFormat(number.doubleValue())),
    NUMBER_WITH_DOT(number -> NumberUtils.formatWithDot(number.doubleValue())),
    TIME(number -> TimeFormatter.ofMilliseconds(number.longValue())
            .with(TimeFormatter.TimeField.YEAR)
            .with(TimeFormatter.TimeField.MONTH)
            .with(TimeFormatter.TimeField.DAY)
            .with(TimeFormatter.TimeField.HOUR)
            .with(TimeFormatter.TimeField.MINUTE)
            .get());

    private final Function<Number, String> formatter;

    LeaderboardFormat(Function<Number, String> formatter) {
        this.formatter = formatter;
    }

    public String format(Number number) {
        return formatter.apply(number);
    }

}
