package dev.matswuuu.scp.condition;

import dev.matswuuu.scp.arena.GameSCPArena;

public interface ConditionValidator<T extends Condition> {

    Class<T> getConditionClass();

    boolean match(T condition, GameSCPArena arena);

}
