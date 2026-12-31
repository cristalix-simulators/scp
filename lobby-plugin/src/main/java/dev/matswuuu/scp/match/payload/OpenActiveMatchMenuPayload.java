package dev.matswuuu.scp.match.payload;

import dev.matswuuu.scp.match.ClientMatchData;
import lombok.Value;

import java.util.Set;

@Value
public class OpenActiveMatchMenuPayload {

    Set<ClientMatchData> matches;

}
