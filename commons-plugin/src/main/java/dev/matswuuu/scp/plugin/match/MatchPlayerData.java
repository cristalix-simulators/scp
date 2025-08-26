package dev.matswuuu.scp.plugin.match;

import dev.matswuuu.scp.plugin.player.StatisticsKey;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @param roles Все роли, которые были в течение игры у игрока
 */
public record MatchPlayerData(UUID id,
                              List<String> roles,
                              Map<StatisticsKey, Long> statistics,
                              MatchResult result) {

}
