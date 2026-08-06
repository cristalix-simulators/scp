package dev.matswuuu.sprukkit.pattern;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FormattingService {

    List<PatternFormatter> formatters;

    @SneakyThrows
    public String format(String string, Map<String, Object> variables) {
        var formatted = formatters.getFirst().format(string, variables);
        for (var i = 1; i < formatters.size(); i++) {
            var formatter = formatters.get(i);
            formatted = formatter.format(formatted, variables);
        }
        return formatted;
    }

    public String format(String string) {
        return format(string, Map.of());
    }

    public String format(String string,
                                            Class<? extends PatternFormatter> type) {
        var formatter = formatters.stream()
                .filter(v -> v.getClass() == type)
                .findFirst()
                .orElseThrow();
        return formatter.format(string, Map.of());
    }

}
