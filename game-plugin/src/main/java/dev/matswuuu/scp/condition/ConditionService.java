package dev.matswuuu.scp.condition;

import dev.matswuuu.scp.arena.GameSCPArena;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ConditionService {

    private final Map<Class<? extends Condition>, ConditionValidator<?>> validatorMap = new HashMap<>();

    public ConditionService() {

    }

    public void registerValidator(ConditionValidator<?> validator) {
        validatorMap.put(validator.getConditionClass(), validator);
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

