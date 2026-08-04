package dev.matswuuu.sprukkit.pattern;

import dev.matswuuu.sprukkit.util.NumberFormatter;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

@Component
public class NumberPatternFormatter implements PatternFormatter {

    public static final String NUMBER = "$formatting-number(%s)";

    @Override
    public Pattern getPattern() {
        return Pattern.compile("\\$formatting-number\\((.*?)\\)");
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

            double number;
            if (NumberUtils.isNumber(stringNumber)) {
                number = Double.parseDouble(stringNumber);
            } else if (stringNumber.equals("null")) {
                number = 0;
            } else {
                number = ((Number) variables.get(stringNumber)).doubleValue();
            }

            var value = NumberFormatter.formatNumber(number);
            result.append(value);
            lastEnd = matcher.end();
        }

        if (lastEnd != -1 && lastEnd < string.length()) {
            result.append(string.substring(lastEnd));
        }

        return lastEnd == -1 ? string : result.toString();
    }

}
