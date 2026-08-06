package dev.matswuuu.sprukkit.pattern;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.permissions.IPermissionContext;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Map;
import java.util.regex.Pattern;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerPatternFormatter implements PatternFormatter {

    public static final String PLAYER_NAME = "$player(%s)";

    IPermissionService permissionService;
    IAccountService accountService;

    @Override
    public Pattern getPattern() {
        return Pattern.compile("\\$player\\((.*?)\\)");
    }

    @SneakyThrows
    @Override
    public String format(String string, Map<String, Object> variables) {
        var result = new StringBuilder();
        var lastEnd = 0;

        var matcher = getMatcher(string);
        while (matcher.find()) {
            var start = matcher.start();
            var end = matcher.end();

            result.append(string, lastEnd, start);
            var context = (IPermissionContext) variables.get("permissionContext");
            var name = context.toDisplayName();
            result.insert(start, name);

            lastEnd = end;
        }

        if (lastEnd != -1 && lastEnd < string.length()) {
            result.append(string.substring(lastEnd));
        }

        return result.toString();
    }

}
