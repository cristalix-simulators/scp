package dev.matswuuu.scp.util;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TranslatableObject {

    private String key;
    private List<Object> args = new ArrayList<>();

    public TranslatableObject(String key, Object... args) {
        this(key, Arrays.asList(args));
    }

    public TranslatableObject(String key) {
        this(key, new ArrayList<>());
    }

    public String i18n(Map<String, Object> variables) {
        if (variables == null) return "null";

        var replacedArgs = new ArrayList<>(args);
        if (!variables.isEmpty()) {
            replacedArgs.replaceAll(arg -> {
                if (!(arg instanceof String string)) return arg;
                return variables.getOrDefault(string, arg);
            });
        }

        return I18n.of(key, replacedArgs.toArray());
    }

}
