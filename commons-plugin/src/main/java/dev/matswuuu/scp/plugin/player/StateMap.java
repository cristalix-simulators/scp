package dev.matswuuu.scp.plugin.player;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class StateMap extends EnumMap<PlayerState, Long> {

    public StateMap() {
        super(PlayerState.class);
    }

    private boolean removeExpired(PlayerState key) {
        var removeTime = get(key);
        if (removeTime != null && removeTime < System.currentTimeMillis()) {
            return remove(key) != null;
        }
        return false;
    }

    @Override
    public Long get(Object key) {
        var removeTime = super.get(key);
        if (removeTime != null && System.currentTimeMillis() > removeTime) {
            remove(key);
            return null;
        } else {
            return removeTime;
        }
    }

    @Override
    public boolean containsKey(Object key) {
        removeExpired((PlayerState) key);
        return super.containsKey(key);
    }

    public boolean containsAnyKey(Collection<PlayerState> keys) {
        return !Collections.disjoint(keySet(), keys);
    }

    public boolean containsAnyKey(PlayerState... keys) {
        return containsAnyKey(Arrays.asList(keys));
    }

    @Override
    public boolean containsValue(Object value) {
        removeExpired((PlayerState) value);
        return super.containsValue(value);
    }

    @Override
    public @NotNull Set<PlayerState> keySet() {
        var keySet = super.keySet();
        keySet.removeIf(this::removeExpired);
        return keySet;
    }

}
