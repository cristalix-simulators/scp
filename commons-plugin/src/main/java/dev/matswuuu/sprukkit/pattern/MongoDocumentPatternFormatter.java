package dev.matswuuu.sprukkit.pattern;

import org.bson.Document;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class MongoDocumentPatternFormatter implements PatternFormatter {

    public static final String NUMBER = "$db(%s)";

    private Object getValue(Object object, List<String> path) {
        if (path.isEmpty()) return object;
        if (!(object instanceof Document document)) return object;
        var o = document.get(path.removeFirst());
        return getValue(o, path);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public Pattern getPattern() {
        return Pattern.compile("\\$db\\((.*?)\\)");
    }

    @Override
    public String format(String string, Map<String, Object> variables) {
        var result = new StringBuilder();
        var lastEnd = -1;

        var document = variables.get("document");
        if (document == null) return string;

        var matcher = getMatcher(string);
        while (matcher.find()) {
            if (lastEnd == -1) lastEnd = 0;
            result.append(string, lastEnd, matcher.start());

            var path = matcher.group(1).split("\\.");
            var value = getValue(document, Arrays.stream(path).collect(Collectors.toList()));

            result.append(value);
            lastEnd = matcher.end();
        }

        if (lastEnd != -1 && lastEnd < string.length()) {
            result.append(string.substring(lastEnd));
        }

        return lastEnd == -1 ? string : result.toString();
    }

}
