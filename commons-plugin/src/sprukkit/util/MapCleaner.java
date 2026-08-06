package dev.matswuuu.sprukkit.util;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.util.SystemPropertyUtils;

import java.util.*;
import java.util.regex.Pattern;

@UtilityClass
public class MapCleaner {

    private final SpelExpressionParser SPEL_PARSER = new SpelExpressionParser();
    private final Pattern EXPRESSION_PATTERN = Pattern.compile("#\\{([^}]+)}");

    public Map<String, Object> convert(Map<String, Object> source) {
        return convert(source, new LinkedHashMap<>());
    }

    public Map<String, Object> convert(Map<String, Object> source, LinkedHashMap<String, Object> result) {
        for (var entry : source.entrySet()) {
            result.put(entry.getKey(), process(entry.getValue()));
        }
        return result;
    }

    public String parse(String text) {
        var matcher = EXPRESSION_PATTERN.matcher(text);
        var result = new StringBuilder();

        while (matcher.find()) {
            var spelExpression = matcher.group(1);
            var expression = SPEL_PARSER.parseExpression(spelExpression);
            var value = expression.getValue(String.class);
            matcher.appendReplacement(result, value == null ? "" : value);
        }
        matcher.appendTail(result);

        return result.toString();
    }


    private Object process(Object value) {
        if (value instanceof Map<?, ?> map) {
            var listLikeMap = getListLike(map);
            if (listLikeMap != null) {
                var list = new ArrayList<Object>(listLikeMap.sequencedValues());
                list.replaceAll(MapCleaner::process);
                return list;
            }

            var processedMap = new HashMap<>();
            for (var entry : map.entrySet()) {
                processedMap.put(entry.getKey(), process(entry.getValue()));
            }
            return processedMap;
        }
        if (value instanceof String string) {
            string = SystemPropertyUtils.resolvePlaceholders(string);
            string = parse(string);
            value = I18n.resolvePlaceholders(string);
        }

        return value;
    }

    private SequencedMap<?, ?> getListLike(Map<?, ?> map) {
        var indexedMap = new TreeMap<Integer, Object>();

        for (var entry : map.entrySet()) {
            if (entry.getKey() instanceof String key) {
                if (NumberUtils.isNumber(key)) {
                    var index = Integer.parseInt(key);
                    indexedMap.put(index, entry.getValue());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }

        var expectedIndex = 0;
        for (var actualIndex : indexedMap.sequencedKeySet()) {
            if (actualIndex != expectedIndex++) {
                return null;
            }
        }

        return indexedMap;
    }

}
