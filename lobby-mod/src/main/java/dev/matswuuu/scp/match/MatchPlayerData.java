package dev.matswuuu.scp.match;

import lombok.Value;

import java.util.List;
import java.util.UUID;
import java.util.regex.MatchResult;

@Value
public class MatchPlayerData {

    UUID id;
    List<String> roles;
//    Map<StatisticsKey, Long> statistics;
    MatchResult result;

}
