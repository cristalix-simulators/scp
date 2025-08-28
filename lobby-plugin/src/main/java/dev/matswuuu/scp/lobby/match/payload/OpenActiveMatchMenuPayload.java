package dev.matswuuu.scp.lobby.match.payload;

import dev.matswuuu.scp.lobby.match.ClientMatchData;
import dev.matswuuu.scp.plugin.match.MatchData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@JsonPayload
@Value
public class OpenActiveMatchMenuPayload {

    Set<ClientMatchData> matches;

}
