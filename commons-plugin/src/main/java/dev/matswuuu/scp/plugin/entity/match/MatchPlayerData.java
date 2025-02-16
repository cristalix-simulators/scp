package dev.matswuuu.scp.plugin.entity.match;

import java.util.List;
import java.util.Map;

/**
 * @param roles Все роли, которые были в течение игры у игрока
 */
public record MatchPlayerData(List<String> roles,
                              Map<String, Integer> statistics,
                              MatchResult result) {

}
