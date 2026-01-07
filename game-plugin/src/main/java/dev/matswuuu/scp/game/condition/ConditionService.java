package dev.matswuuu.scp.game.condition;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.plugin.condition.Condition;
import dev.matswuuu.scp.plugin.condition.Conditional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConditionService {

    Map<Class<? extends Condition>, ConditionValidator<?>> validatorMap = new HashMap<>();

    public ConditionService(Set<ConditionValidator<?>> validators) {
        for (var validator : validators) {
            validatorMap.put(validator.getConditionClass(), validator);
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Condition> boolean match(T condition, GameSCPArena arena) {
        var validator = (ConditionValidator<T>) validatorMap.get(condition.getClass());
        if (validator == null) {
            throw new IllegalArgumentException("Condition validator for class " + condition.getClass() + " not found");
        }
        return validator.match(condition, arena);
    }

    public boolean match(Conditional conditional, GameSCPArena arena) {
        for (var condition : conditional.getConditions()) {
            if (!match(condition, arena)) return false;
        }
        return true;
    }

}

