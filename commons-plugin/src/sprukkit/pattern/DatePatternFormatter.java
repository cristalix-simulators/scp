package dev.matswuuu.sprukkit.pattern;

import dev.matswuuu.sprukkit.util.TimeFormatter;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

@Component
public class DatePatternFormatter implements PatternFormatter {

    public static final String DATE = "$data(%s)";

    @Override
    public Pattern getPattern() {
        return Pattern.compile("\\$date\\((.*?)\\)");
    }

    @Override
    public String format(String string, Map<String, Object> variables) {
        var result = new StringBuilder();
        var lastEnd = -1;

        var matcher = getMatcher(string);
        while (matcher.find()) {
            if (lastEnd == -1) lastEnd = 0;
            result.append(string, lastEnd, matcher.start());

            var stringNumber = matcher.group(1);

            long number;
            if (NumberUtils.isNumber(stringNumber)) {
                number = (long) Double.parseDouble(stringNumber);
            } else if (stringNumber.equals("null")) {
                number = 0;
            } else {
                number = ((Number) variables.get(stringNumber)).longValue();
            }

            String value;
            if (number > 1_000) {
                value = TimeFormatter.ofMilliseconds(number)
                        .with(TimeFormatter.TimeField.YEAR)
                        .with(TimeFormatter.TimeField.MONTH)
                        .with(TimeFormatter.TimeField.DAY)
                        .with(TimeFormatter.TimeField.HOUR)
                        .with(TimeFormatter.TimeField.MINUTE)
                        .get();
            } else {
                value = "0";
            }
            result.append(value);
            lastEnd = matcher.end();
        }

        if (lastEnd != -1 && lastEnd < string.length()) {
            result.append(string.substring(lastEnd));
        }

        return lastEnd == -1 ? string : result.toString();
    }

}
