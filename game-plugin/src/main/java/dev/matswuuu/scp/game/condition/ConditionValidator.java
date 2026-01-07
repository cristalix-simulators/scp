package dev.matswuuu.scp.game.condition;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.plugin.condition.Condition;

public interface ConditionValidator<T extends Condition> {

    Class<T> getConditionClass();

    boolean match(T condition, GameSCPArena arena);

}
