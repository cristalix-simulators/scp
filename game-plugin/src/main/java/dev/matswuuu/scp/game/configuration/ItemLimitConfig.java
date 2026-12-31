package dev.matswuuu.scp.game.configuration;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Data
public class ItemLimitConfig {

    private Map<String, Set<String>> groups = new HashMap<>();
    private Map<String, Integer> limits = new HashMap<>();

}
