package dev.matswuuu.scp.match.payload;

import dev.matswuuu.scp.match.MatchData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenActiveMatchMenuPayload {

    List<MatchData> matches;

}
