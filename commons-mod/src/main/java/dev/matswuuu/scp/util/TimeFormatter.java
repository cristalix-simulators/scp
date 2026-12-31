package dev.matswuuu.scp.util;

import gg.cristalix.i18n.I18n;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.text.DecimalFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Accessors(fluent = true, chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimeFormatter {

    public static final long MILLISECOND = 1;
    public static final long SECOND = 1_000 * MILLISECOND;
    public static final long MINUTE = 60 * SECOND;
    public static final long HOUR = 60 * MINUTE;
    public static final long DAY = 24 * HOUR;
    public static final long WEEK = 7 * DAY;
    public static final long MONTH = 30 * DAY;
    public static final long YEAR = 365 * DAY;

    public static final String UTIL_TIME_TIME_LEFT = "beeswarm.util.time.time-left";
    public static final String UTIL_TIME_SECOND = "beeswarm.util.time.second";
    public static final String UTIL_TIME_MINUTE = "beeswarm.util.time.minute";
    public static final String UTIL_TIME_HOUR = "beeswarm.util.time.hour";
    public static final String UTIL_TIME_DAY = "beeswarm.util.time.day";
    public static final String UTIL_TIME_WEEK = "beeswarm.util.time.week";
    public static final String UTIL_TIME_MONTH = "beeswarm.util.time.month";
    public static final String UTIL_TIME_YEAR = "beeswarm.util.time.year";

    Collection<TimeField> fields = new HashSet<>();
    long end;

    DecimalFormat format = new DecimalFormat("#.##");

    public TimeFormatter(long end) {
        this.end = end;
    }

    public static TimeFormatter of(TimeUnit timeUnit, long time) {
        return new TimeFormatter(timeUnit.toMillis(time));
    }

    public static TimeFormatter ofMilliseconds(long milliseconds) {
        return of(TimeUnit.MILLISECONDS, milliseconds);
    }

    public static String parse(String durationStr) {
        if (!durationStr.startsWith("pt")) {
            durationStr = "PT" + durationStr;
        }

        var millis = Duration.parse(durationStr).toMillis();
        return ofMilliseconds(millis)
                .with(TimeField.YEAR)
                .with(TimeField.MONTH)
                .with(TimeField.WEEK)
                .with(TimeField.DAY)
                .with(TimeField.HOUR)
                .with(TimeField.MINUTE)
                .with(TimeField.SECOND)
                .with(TimeField.MILLISECOND)
                .get();
    }

    public TimeFormatter with(Collection<TimeField> timeFields) {
        fields.addAll(timeFields);
        return this;
    }

    public TimeFormatter with(TimeField... timeFields) {
        return with(Arrays.asList(timeFields));
    }

    public String get(String beforeTime) {
        var args = new ArrayList<>();
        args.add(beforeTime);

        var difference = end;

        if (fields.contains(TimeField.YEAR)) {
            var years = difference / YEAR;
            difference = difference % YEAR;
            if (years > 0) {
                args.add(I18n.of(UTIL_TIME_YEAR, years));
            }
        }
        if (fields.contains(TimeField.MONTH)) {
            var months = difference / MONTH;
            difference = difference % MONTH;
            if (months > 0) {
                args.add(I18n.of(UTIL_TIME_MONTH, months));
            }
        }
        if (fields.contains(TimeField.WEEK)) {
            var weeks = difference / WEEK;
            difference = difference % WEEK;
            if (weeks > 0) {
                args.add(I18n.of(UTIL_TIME_WEEK, weeks));
            }
        }
        if (fields.contains(TimeField.DAY)) {
            var days = difference / DAY;
            difference = difference % DAY;
            if (days > 0) {
                args.add(I18n.of(UTIL_TIME_DAY, days));
            }
        }
        if (fields.contains(TimeField.HOUR)) {
            var hours = difference / HOUR;
            difference = difference % HOUR;
            if (hours > 0) {
                args.add(I18n.of(UTIL_TIME_HOUR, hours));
            }
        }
        if (fields.contains(TimeField.MINUTE)) {
            var minutes = difference / MINUTE;
            difference = difference % MINUTE;
            if (minutes > 0) {
                args.add(I18n.of(UTIL_TIME_MINUTE, minutes));
            }
        }
        if (fields.contains(TimeField.SECOND)) {
            var ms = (double) difference / SECOND;
            if (ms > 0) {
                args.add(I18n.of(UTIL_TIME_SECOND, format.format(ms)));
            }
        }

        return I18n.of(UTIL_TIME_TIME_LEFT, args.toArray());
    }

    public String get() {
        return get("");
    }

    public enum TimeField {
        YEAR,
        MONTH,
        WEEK,
        DAY,
        HOUR,
        MINUTE,
        SECOND,
        MILLISECOND,
    }

}
