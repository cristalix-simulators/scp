package dev.matswuuu.scp.lobby.plugin.entity.match;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class MatchPlayerData {

    final List<String> roles = new ArrayList<>();

    MatchResult result;
    int kills;
    int deaths;

}
