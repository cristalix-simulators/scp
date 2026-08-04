package dev.matswuuu.sprukkit.statistic;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.Nullable;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

@Accessors(chain = true, fluent = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class SearchOptions {

    String key;
    String keyValue;

    @Nullable
    LocalDateTime from;
    @Nullable
    LocalDateTime to;

    @Nullable
    Set<UUID> hiddenPlayers;

    static ChronoUnit toChronoUnit(Duration duration) {
        if (duration.toDays() / 365 >= 1) return ChronoUnit.YEARS;
        if (duration.toDays() / 30 >= 1) return ChronoUnit.MONTHS;
        if (duration.toDays() / 7 >= 1) return ChronoUnit.WEEKS;
        if (duration.toDays() > 0) return ChronoUnit.DAYS;
        if (duration.toHours() > 0) return ChronoUnit.HOURS;
        if (duration.toMinutes() > 0) return ChronoUnit.MINUTES;
        if (duration.getSeconds() > 0) return ChronoUnit.SECONDS;
        if (duration.toNanos() > 0) return ChronoUnit.NANOS;
        return null;
    }

    static ZonedDateTime floorToPeriod(ZonedDateTime dateTime, Duration duration) {
        var unit = toChronoUnit(duration);
        if (unit == null) {
            throw new IllegalArgumentException("Duration does not map cleanly to a ChronoUnit: " + duration);
        }

        long amount;
        if (unit.isTimeBased()) {
            amount = duration.toNanos() / unit.getDuration().toNanos();
            var secondsPerUnit = unit.getDuration().getSeconds();
            var secondsPerPeriod = secondsPerUnit * amount;
            var epochSec = dateTime.toEpochSecond();
            var flooredEpoch = (epochSec / secondsPerPeriod) * secondsPerPeriod;
            return ZonedDateTime.ofInstant(Instant.ofEpochSecond(flooredEpoch), dateTime.getZone());
        } else if (unit.isDateBased()) {
            switch (unit) {
                case DAYS:
                    amount = duration.toDays();
                    var dayExcess = (dateTime.getDayOfMonth() - 1) % amount;
                    return dateTime.truncatedTo(ChronoUnit.DAYS).minusDays(dayExcess);
                case WEEKS:
                    amount = duration.toDays() / 7;
                    return dateTime.with(DayOfWeek.MONDAY).truncatedTo(ChronoUnit.DAYS);
                case MONTHS:
                    amount = duration.toDays() / 30;
                    var monthExcess = (dateTime.getMonthValue() - 1) % amount;
                    return dateTime.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS).minusMonths(monthExcess);
                case YEARS:
                    amount = duration.toDays() / 365;
                    var yearExcess = (dateTime.getYear() % amount);
                    return ZonedDateTime.of(
                            LocalDate.of(dateTime.getYear() - (int) yearExcess, 1, 1),
                            LocalTime.MIDNIGHT,
                            dateTime.getZone()
                    );
                default:
                    throw new IllegalArgumentException("Unsupported date-based unit: " + unit);
            }
        }

        throw new IllegalArgumentException("Unsupported unit: " + unit);
    }

    public SearchOptions period(Duration period) {
        var now = ZonedDateTime.now();
        var rounded = floorToPeriod(now, period);
        from(rounded.toLocalDateTime());
        to(now.toLocalDateTime());
        return this;
    }

}
