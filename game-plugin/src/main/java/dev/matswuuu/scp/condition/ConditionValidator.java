package dev.matswuuu.scp.condition;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.plugin.condition.Condition;

public interface ConditionValidator<T extends Condition> {

    Class<T> getConditionClass();

    boolean match(T condition, GameSCPArena arena);

}
