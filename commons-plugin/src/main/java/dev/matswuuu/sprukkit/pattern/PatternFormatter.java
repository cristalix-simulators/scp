package dev.matswuuu.sprukkit.pattern;

import org.springframework.core.Ordered;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface PatternFormatter extends Ordered {

    @Override
    default int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    Pattern getPattern();

    String format(String string, Map<String, Object> variables);

    default Matcher getMatcher(String string) {
        return getPattern().matcher(string);
    }

}
